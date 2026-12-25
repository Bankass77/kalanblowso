package ml.kalanblowso.identityaccess.infrastructure.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.SignedJWT;
import ml.kalanblowso.identityaccess.application.port.output.AccountCredentialRepository;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.application.port.output.TotpCredentialRepository;
import ml.kalanblowso.identityaccess.application.service.TotpCodeGenerator;
import ml.kalanblowso.identityaccess.application.service.TotpSecretCipher;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountCredential;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.model.RoleAssignment;
import ml.kalanblowso.identityaccess.domain.model.TotpCredential;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

/**
 * Flux Authorization Code + PKCE complet (I5) : login formulaire, MFA,
 * code, echange de tokens, assertions sur les claims reels.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(
        classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class AuthorizationServerFlowTest {

    @TestConfiguration
    static class TestSignConfig {
        @Bean
        @Primary
        JWKSource<SecurityContext> testJwkSource(DataSource dataSource) throws Exception {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            KeyPair keyPair = generator.generateKeyPair();
            RSAKey rsaKey = new RSAKey.Builder((RSAPublicKey) keyPair.getPublic())
                    .privateKey((RSAPrivateKey) keyPair.getPrivate())
                    .keyID("test-signing-key")
                    .algorithm(JWSAlgorithm.RS256)
                    .build();
            // Tables OAuth2 JDBC sur H2 (en production : changelogs Liquibase 010-012)
            JdbcTemplate jdbc = new JdbcTemplate(dataSource);
            jdbc.execute("DROP TABLE IF EXISTS oauth2_authorization");
            jdbc.execute("DROP TABLE IF EXISTS oauth2_authorization_consent");
            jdbc.execute("DROP TABLE IF EXISTS oauth2_registered_client");
            try (var connection = dataSource.getConnection()) {
                ScriptUtils.executeSqlScript(connection,
                        new ClassPathResource("org/springframework/security/oauth2/server/authorization/client/oauth2-registered-client-schema.sql"));
                ScriptUtils.executeSqlScript(connection,
                        new ClassPathResource("org/springframework/security/oauth2/server/authorization/oauth2-authorization-schema.sql"));
                ScriptUtils.executeSqlScript(connection,
                        new ClassPathResource("org/springframework/security/oauth2/server/authorization/oauth2-authorization-consent-schema.sql"));
            } catch (Exception e) {
                throw new IllegalStateException("Init schema OAuth2 H2 impossible", e);
            }
            return new ImmutableJWKSet<>(new JWKSet(rsaKey));
        }
    }

    private static final String CLIENT_ID = "kalanblowso-bff";
    private static final String CLIENT_SECRET = "test-bff-secret";
    private static final String REDIRECT_URI = "http://localhost:8080/login/oauth2/code/kalanblowso-bff";
    private static final byte[] TOTP_SECRET = "12345678901234567890".getBytes(StandardCharsets.UTF_8);
    private static final Pattern CSRF_PATTERN = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private AccountCredentialRepository credentialRepository;
    @Autowired
    private RoleAssignmentRepository roleAssignmentRepository;
    @Autowired
    private TotpCredentialRepository totpCredentialRepository;
    @Autowired
    private TotpSecretCipher totpCipher;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private AccountId staffId;
    private AccountId parentId;

    @BeforeEach
    void seedUsers() {
        staffId = new AccountId(UUID.randomUUID());
        accountRepository.save(new Account(staffId, "as-directeur@example.ml", AccountStatus.ACTIVE, null));
        credentialRepository.save(new AccountCredential(
                staffId, passwordEncoder.encode("BonMotDePasse1!"), 0, null, null, null));
        roleAssignmentRepository.save(new RoleAssignment(staffId, "DIRECTEUR", "ETABLISSEMENT", "ETAB-A",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)));
        long step = Instant.now().getEpochSecond() / 30;
        totpCredentialRepository.save(new TotpCredential(
                staffId, totpCipher.encrypt(TOTP_SECRET), true, step - 1, 0, null));

        parentId = new AccountId(UUID.randomUUID());
        accountRepository.save(new Account(parentId, "as-parent@example.ml", AccountStatus.ACTIVE, null));
        credentialRepository.save(new AccountCredential(
                parentId, passwordEncoder.encode("ParentMotDePasse1!"), 0, null, null, null));
    }

    private record LoginResult(MockHttpSession session, String sessionIdAfterLogin) {}

    private String csrfToken(MockHttpSession session, String page) throws Exception {
        MvcResult result = mockMvc.perform(get(page).session(session)).andExpect(status().isOk()).andReturn();
        String html = result.getResponse().getContentAsString();
        Matcher matcher = CSRF_PATTERN.matcher(html);
        assertThat(matcher.find()).as("jeton CSRF dans %s", page).isTrue();
        return matcher.group(1);
    }

    private LoginResult login(MockHttpSession session, String username, String password) throws Exception {
        String csrf = csrfToken(session, "/login");
        String beforeId = session.getId();
        MvcResult result = mockMvc.perform(post("/login").session(session)
                        .param("username", username).param("password", password).param("_csrf", csrf))
                .andReturn();
        MockHttpSession after = (MockHttpSession) result.getRequest().getSession(false);
        assertThat(after).as("session apres login").isNotNull();
        assertThat(after.getId()).as("session id regenere apres authentification").isNotEqualTo(beforeId);
        return new LoginResult(after, after.getId());
    }

    private String pkceChallenge(String verifier) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.UTF_8));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
    }

    private String randomVerifier() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String authorizeUrl(String verifier) throws Exception {
        return "/oauth2/authorize?response_type=code&client_id=" + CLIENT_ID
                + "&redirect_uri=" + REDIRECT_URI + "&scope=openid&state=etat-1&nonce=nonce-1"
                + "&code_challenge=" + pkceChallenge(verifier) + "&code_challenge_method=S256";
    }

    private JsonNode exchangeCode(MockHttpSession session, String code, String verifier) throws Exception {
        String response = mockMvc.perform(post("/oauth2/token").session(session)
                        .with(httpBasic(CLIENT_ID, CLIENT_SECRET))
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("grant_type", "authorization_code")
                        .param("code", code)
                        .param("redirect_uri", REDIRECT_URI)
                        .param("code_verifier", verifier))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response);
    }

    private String extractCode(String location) {
        assertThat(location).contains("code=");
        Matcher matcher = Pattern.compile("[?&]code=([^&]+)").matcher(location);
        assertThat(matcher.find()).isTrue();
        return matcher.group(1);
    }

    @Test
    void shouldServeDiscoveryAndJwks() throws Exception {
        mockMvc.perform(get("/.well-known/openid-configuration"))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.issuer").exists())
                .andExpect(MockMvcResultMatchers.jsonPath("$.jwks_uri").exists());
        mockMvc.perform(get("/oauth2/jwks"))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.keys[0].kty").value("RSA"));
    }

    @Test
    void shouldCompleteStaffFlowWithTotpAndIssueTokensWithClaims() throws Exception {
        MockHttpSession session = new MockHttpSession();
        LoginResult login = login(session, "as-directeur@example.ml", "BonMotDePasse1!");
        String verifier = randomVerifier();

        // Apres mot de passe seul, l'AS n'emet pas de code : redirection vers le defi TOTP
        MvcResult authorizeResult = mockMvc.perform(get(authorizeUrl(verifier)).session(login.session()))
                .andReturn();
        String locationAfterPassword = authorizeResult.getResponse().getRedirectedUrl();
        assertThat(locationAfterPassword).contains("/login/totp");

        String csrf = csrfToken(login.session(), "/login/totp");
        String code = TotpCodeGenerator.codeAt(TOTP_SECRET, Instant.now().getEpochSecond());
        mockMvc.perform(post("/login/totp").session(login.session())
                        .param("code", code).param("_csrf", csrf))
                .andReturn();

        String location = mockMvc.perform(get(authorizeUrl(verifier)).session(login.session()))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        String authorizationCode = extractCode(location);

        JsonNode tokens = exchangeCode(login.session(), authorizationCode, verifier);
        assertThat(tokens.hasNonNull("access_token")).isTrue();
        assertThat(tokens.hasNonNull("id_token")).isTrue();
        assertThat(tokens.hasNonNull("refresh_token")).isTrue();

        var accessClaims = SignedJWT.parse(tokens.get("access_token").asText()).getJWTClaimsSet();
        assertThat(accessClaims.getAudience()).contains("kalanblowso-api");
        assertThat(accessClaims.getSubject()).isEqualTo(staffId.getId().toString());
        assertThat(accessClaims.getClaims()).as("aucune donnee civile").doesNotContainKeys("email", "matricule", "ine");
        assertThat(accessClaims.getClaim("roles")).asList().contains("DIRECTEUR");
        assertThat(accessClaims.getClaim("perimeters")).asList().contains("ETABLISSEMENT:ETAB-A");

        var idClaims = SignedJWT.parse(tokens.get("id_token").asText()).getJWTClaimsSet();
        assertThat(idClaims.getClaim("nonce")).isEqualTo("nonce-1");
        assertThat(idClaims.getClaim("auth_time")).isNotNull();
        assertThat(idClaims.getClaim("amr")).asList().contains("pwd", "otp");
    }

    @Test
    void shouldCompleteParentFlowWithoutTotp() throws Exception {
        MockHttpSession session = new MockHttpSession();
        LoginResult login = login(session, "as-parent@example.ml", "ParentMotDePasse1!");
        String verifier = randomVerifier();

        String location = mockMvc.perform(get(authorizeUrl(verifier)).session(login.session()))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        JsonNode tokens = exchangeCode(login.session(), extractCode(location), verifier);

        var idClaims = SignedJWT.parse(tokens.get("id_token").asText()).getJWTClaimsSet();
        assertThat(idClaims.getClaim("amr")).asList().containsExactly("pwd");
        var accessClaims = SignedJWT.parse(tokens.get("access_token").asText()).getJWTClaimsSet();
        assertThat(accessClaims.getClaim("perimeters")).isNull();
    }

    @Test
    void shouldRejectMissingPkceWrongVerifierReusedCodeAndBadRedirect() throws Exception {
        MockHttpSession session = new MockHttpSession();
        LoginResult login = login(session, "as-parent@example.ml", "ParentMotDePasse1!");

        // PKCE manquant : rejete. Le redirect_uri etant valide, l'erreur
        // OAuth2 est renvoyee par redirection (error=invalid_request, aucun code).
        MvcResult missingPkce = mockMvc.perform(get("/oauth2/authorize?response_type=code&client_id=" + CLIENT_ID
                        + "&redirect_uri=" + REDIRECT_URI + "&scope=openid&state=x").session(login.session()))
                .andReturn();
        assertThat(missingPkce.getResponse().getStatus()).isEqualTo(302);
        assertThat(missingPkce.getResponse().getRedirectedUrl())
                .contains("error=invalid_request").doesNotContain("code=");

        // redirect_uri non enregistre : jamais de redirection vers l'URI attaquante
        String verifier = randomVerifier();
        MvcResult badRedirect = mockMvc.perform(get(authorizeUrl(verifier)
                        .replace(REDIRECT_URI, "http://evil.example/callback")).session(login.session()))
                .andReturn();
        assertThat(badRedirect.getResponse().getStatus()).isEqualTo(400);

        // Code valide, mauvais verifier a l'echange
        String location = mockMvc.perform(get(authorizeUrl(verifier)).session(login.session()))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        String code = extractCode(location);
        mockMvc.perform(post("/oauth2/token").session(login.session())
                        .with(httpBasic(CLIENT_ID, CLIENT_SECRET))
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("grant_type", "authorization_code").param("code", code)
                        .param("redirect_uri", REDIRECT_URI).param("code_verifier", "mauvais-verifier-test"))
                .andExpect(status().isBadRequest());

        // Bon echange puis rejeu du meme code : rejete
        exchangeCode(login.session(), code, verifier);
        mockMvc.perform(post("/oauth2/token").session(login.session())
                        .with(httpBasic(CLIENT_ID, CLIENT_SECRET))
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("grant_type", "authorization_code").param("code", code)
                        .param("redirect_uri", REDIRECT_URI).param("code_verifier", verifier))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRotateRefreshTokenAndRejectReuse() throws Exception {
        MockHttpSession session = new MockHttpSession();
        LoginResult login = login(session, "as-parent@example.ml", "ParentMotDePasse1!");
        String verifier = randomVerifier();
        String location = mockMvc.perform(get(authorizeUrl(verifier)).session(login.session()))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        JsonNode tokens = exchangeCode(login.session(), extractCode(location), verifier);
        String oldRefresh = tokens.get("refresh_token").asText();

        String refreshed = mockMvc.perform(post("/oauth2/token").session(login.session())
                        .with(httpBasic(CLIENT_ID, CLIENT_SECRET))
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("grant_type", "refresh_token").param("refresh_token", oldRefresh))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode refreshedTokens = objectMapper.readTree(refreshed);
        assertThat(refreshedTokens.get("refresh_token").asText()).isNotEqualTo(oldRefresh);

        mockMvc.perform(post("/oauth2/token").session(login.session())
                        .with(httpBasic(CLIENT_ID, CLIENT_SECRET))
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("grant_type", "refresh_token").param("refresh_token", oldRefresh))
                .andExpect(status().isBadRequest());
    }

    private JsonNode refresh(MockHttpSession session, String refreshToken) throws Exception {
        String refreshed = mockMvc.perform(post("/oauth2/token").session(session)
                        .with(httpBasic(CLIENT_ID, CLIENT_SECRET))
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("grant_type", "refresh_token").param("refresh_token", refreshToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(refreshed);
    }

    @Test
    void shouldDropRevokedRolesOnRefresh() throws Exception {
        roleAssignmentRepository.save(new RoleAssignment(parentId, "PARENT", "ETABLISSEMENT", "ETAB-B",
                LocalDate.of(2026, 1, 1), LocalDate.now().plusDays(30)));
        MockHttpSession session = login(new MockHttpSession(), "as-parent@example.ml", "ParentMotDePasse1!").session();
        String verifier = randomVerifier();
        String location = mockMvc.perform(get(authorizeUrl(verifier)).session(session))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        JsonNode tokens = exchangeCode(session, extractCode(location), verifier);
        var before = SignedJWT.parse(tokens.get("access_token").asText()).getJWTClaimsSet();
        assertThat(before.getClaim("roles")).asList().contains("PARENT");

        // Revocation : attributions supprimees, le prochain token n'a plus le role (D-S1/IA-10).
        roleAssignmentRepository.deleteByAccountId(parentId);
        JsonNode refreshed = refresh(session, tokens.get("refresh_token").asText());
        var after = SignedJWT.parse(refreshed.get("access_token").asText()).getJWTClaimsSet();
        assertThat(after.getClaim("roles")).isNull();
        assertThat(after.getClaim("perimeters")).isNull();
    }

    @Test
    void shouldRejectRefreshWhenAccountDisabled() throws Exception {
        MockHttpSession session = login(new MockHttpSession(), "as-parent@example.ml", "ParentMotDePasse1!").session();
        String verifier = randomVerifier();
        String location = mockMvc.perform(get(authorizeUrl(verifier)).session(session))
                .andExpect(status().is3xxRedirection())
                .andReturn().getResponse().getRedirectedUrl();
        JsonNode tokens = exchangeCode(session, extractCode(location), verifier);

        accountRepository.save(new Account(parentId, "as-parent@example.ml", AccountStatus.DISABLED, null));

        // Compte desactive : le refresh (nouveau customizer) refuse, effet <= delai IA-10.
        mockMvc.perform(post("/oauth2/token").session(session)
                        .with(httpBasic(CLIENT_ID, CLIENT_SECRET))
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("grant_type", "refresh_token")
                        .param("refresh_token", tokens.get("refresh_token").asText()))
                .andExpect(status().isBadRequest());
    }
}
