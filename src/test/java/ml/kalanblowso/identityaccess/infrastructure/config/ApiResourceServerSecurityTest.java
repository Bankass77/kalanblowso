package ml.kalanblowso.identityaccess.infrastructure.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tranche Resource Server (D-S1/D-S2) : vrais JWT signes RS256,
 * decodeur branche sur la cle publique de test, serveur reel sur port aleatoire.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiResourceServerSecurityTest {

    static final String ISSUER = "http://localhost:8080";
    static final String AUDIENCE = "kalanblowso-api";

    @TestConfiguration
    static class TestJwtConfig {
        static final KeyPair KEY_PAIR = generate();

        private static KeyPair generate() {
            try {
                KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
                generator.initialize(2048);
                return generator.generateKeyPair();
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }

        @Bean
        @Primary
        JwtDecoder testJwtDecoder() {
            NimbusJwtDecoder decoder = NimbusJwtDecoder
                    .withPublicKey((RSAPublicKey) KEY_PAIR.getPublic())
                    .build();
            decoder.setJwtValidator(SecurityConfig.jwtValidator(ISSUER, AUDIENCE));
            return decoder;
        }

        @Bean
        @Primary
        JwtEncoder testJwtEncoder() {
            RSAKey rsaKey = new RSAKey.Builder((RSAPublicKey) KEY_PAIR.getPublic())
                    .privateKey((RSAPrivateKey) KEY_PAIR.getPrivate())
                    .keyID("test-key")
                    .build();
            JWKSource<SecurityContext> source = new ImmutableJWKSet<>(new JWKSet(rsaKey));
            return new NimbusJwtEncoder(source);
        }
    }

    @LocalServerPort
    private int port;

    @Autowired
    private JwtEncoder jwtEncoder;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    private String token(String issuer, String audience, Instant expiresAt) {
        Instant issuedAt = expiresAt.isBefore(Instant.now()) ? expiresAt.minusSeconds(3600) : Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .audience(List.of(audience))
                .subject(UUID.randomUUID().toString())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private int get(String path, String bearerToken) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).GET();
        if (bearerToken != null) {
            builder.header("Authorization", "Bearer " + bearerToken);
        }
        HttpResponse<String> response = httpClient.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        return response.statusCode();
    }

    // Endpoint versionne existant : sonde de traversee de la chaine (404 = controleur atteint).
    // Les endpoints non versionnes sont actuellement casses en HTTP reel par
    // spring.mvc.apiversion.use.path-segment (bug de config preexistant, consigne au ledger).
    private static final String GROUP_DASHBOARD = "/api/v1/school-years/" + UUID.randomUUID();

    @Test
    void shouldRejectUnauthenticatedApiCallWith401() throws Exception {
        assertThat(get(GROUP_DASHBOARD, null)).isEqualTo(401);
    }

    @Test
    void shouldAcceptValidSignedToken() throws Exception {
        String token = token(ISSUER, AUDIENCE, Instant.now().plusSeconds(300));
        // 404 du controleur (dashboard absent) = la chaine JWT a laisse passer
        assertThat(get(GROUP_DASHBOARD, token)).isEqualTo(404);
    }

    @Test
    void shouldRejectExpiredToken() throws Exception {
        String token = token(ISSUER, AUDIENCE, Instant.now().minusSeconds(60));
        assertThat(get(GROUP_DASHBOARD, token)).isEqualTo(401);
    }

    @Test
    void shouldRejectWrongAudience() throws Exception {
        String token = token(ISSUER, "autre-api", Instant.now().plusSeconds(300));
        assertThat(get(GROUP_DASHBOARD, token)).isEqualTo(401);
    }

    @Test
    void shouldRejectWrongIssuer() throws Exception {
        String token = token("http://evil.example", AUDIENCE, Instant.now().plusSeconds(300));
        assertThat(get(GROUP_DASHBOARD, token)).isEqualTo(401);
    }

    @Test
    void shouldRejectUnsignedToken() throws Exception {
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("{\"alg\":\"none\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String payload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(("{\"iss\":\"" + ISSUER + "\",\"aud\":[\"" + AUDIENCE + "\"],"
                        + "\"sub\":\"" + UUID.randomUUID() + "\",\"exp\":"
                        + Instant.now().plusSeconds(300).getEpochSecond() + "}").getBytes(StandardCharsets.UTF_8));
        assertThat(get(GROUP_DASHBOARD, header + "." + payload + ".")).isEqualTo(401);
    }

    @Test
    void shouldRejectTokenSignedWithWrongKey() throws Exception {
        // Meme claims valides, mais signature par une cle etrangere.
        var otherKeyPair = generateKeyPair();
        RSAKey otherKey = new RSAKey.Builder((RSAPublicKey) otherKeyPair.getPublic())
                .privateKey((RSAPrivateKey) otherKeyPair.getPrivate())
                .keyID("test-key")
                .build();
        var otherEncoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(otherKey)));
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .audience(java.util.List.of(AUDIENCE))
                .subject(UUID.randomUUID().toString())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(300))
                .build();
        String forged = otherEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
        assertThat(get(GROUP_DASHBOARD, forged)).isEqualTo(401);
    }

    @Test
    void shouldRejectIdTokenUsedAsAccessToken() throws Exception {
        // ID token signe par la bonne cle mais audience = client BFF, pas l'API (D-S1).
        assertThat(get(GROUP_DASHBOARD, token(ISSUER, "kalanblowso-bff", Instant.now().plusSeconds(300))))
                .isEqualTo(401);
    }

    private static java.security.KeyPair generateKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    void shouldPermitOnlyHealthOutsideApi() throws Exception {
        assertThat(get("/actuator/health", null)).isEqualTo(200);
        assertThat(get("/swagger-ui/index.html", null)).isEqualTo(403);
    }
}
