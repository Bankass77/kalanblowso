package ml.kalanblowso.identityaccess.infrastructure.config;

import ml.kalanblowso.identityaccess.application.port.output.AccountCredentialRepository;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountCredential;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;

import javax.sql.DataSource;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Flux BFF embarque (I6, D-S3) en HTTP reel : le navigateur ne voit jamais
 * un token, la session BFF est un cookie Secure/HttpOnly/host-only, le
 * logout termine les sessions BFF et provider. Port fixe : les URLs
 * d'enregistrement du client OAuth2 doivent correspondre exactement.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT, properties = {
        "server.port=18099",
        "app.security.issuer-uri=http://localhost:18099",
        "app.bff.base-url=http://localhost:18099",
        "app.bff.redirect-uris=http://localhost:18099/bff/login/callback",
        "app.bff.post-logout-redirect-uris=http://localhost:18099/bff/logout/done"
})
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class BffFlowTest {

    @TestConfiguration
    static class OAuth2SchemaConfig {
        @Bean
        String initOAuth2Schema(DataSource dataSource) throws Exception {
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
            }
            return "ok";
        }
    }

    private static final String BASE = "http://localhost:18099";
    private static final Pattern CSRF_PATTERN = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"");
    private static final Pattern CSRF_JSON_PATTERN = Pattern.compile("\"csrfToken\"\\s*:\\s*\"([^\"]+)\"");

    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private AccountCredentialRepository credentialRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private AccountId parentId;

    @BeforeEach
    void seedParent() {
        parentId = new AccountId(UUID.randomUUID());
        accountRepository.save(new Account(parentId, "bff-parent@example.ml", AccountStatus.ACTIVE, null));
        credentialRepository.save(new AccountCredential(
                parentId, passwordEncoder.encode("ParentMotDePasse1!"), 0, null, null, null));
    }

    /** Navigateur manuel : cookies replayes explicitement (cookies Secure sur HTTP de test). */
    static class Browser {
        private final HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        private final Map<String, String> cookies = new LinkedHashMap<>();

        HttpResponse<String> send(HttpRequest.Builder builder) throws Exception {
            if (!cookies.isEmpty()) {
                StringBuilder header = new StringBuilder();
                cookies.forEach((name, value) -> {
                    if (!header.isEmpty()) header.append("; ");
                    header.append(name).append("=").append(value);
                });
                builder.header("Cookie", header.toString());
            }
            HttpResponse<String> response = client.send(builder.build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            response.headers().allValues("Set-Cookie").forEach(this::capture);
            return response;
        }

        private void capture(String setCookie) {
            String pair = setCookie.split(";", 2)[0];
            int eq = pair.indexOf('=');
            if (eq > 0) {
                String name = pair.substring(0, eq).trim();
                String value = pair.substring(eq + 1).trim();
                if (value.isEmpty()) {
                    cookies.remove(name);
                } else {
                    cookies.put(name, value);
                }
            }
        }

        HttpResponse<String> get(String url) throws Exception {
            return send(HttpRequest.newBuilder(URI.create(url)).GET());
        }

        HttpResponse<String> postForm(String url, String formBody, Map<String, String> headers) throws Exception {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(formBody));
            headers.forEach(builder::header);
            return send(builder);
        }
    }

    private static String location(HttpResponse<?> response) {
        return response.headers().firstValue("Location").orElse("");
    }

    private static String csrfFromHtml(String html) {
        Matcher matcher = CSRF_PATTERN.matcher(html);
        assertThat(matcher.find()).as("jeton CSRF dans la page login").isTrue();
        return matcher.group(1);
    }

    private static String csrfFromJson(String json) {
        Matcher matcher = CSRF_JSON_PATTERN.matcher(json);
        assertThat(matcher.find()).as("csrfToken dans /bff/session").isTrue();
        return matcher.group(1);
    }

    private static String queryParam(String url, String name) {
        Matcher matcher = Pattern.compile("[?&]" + Pattern.quote(name) + "=([^&]+)").matcher(url);
        assertThat(matcher.find()).as("parametre %s dans %s", name, url).isTrue();
        return matcher.group(1);
    }

    @Test
    void shouldCompleteBffLoginWithoutExposingTokensAndLogoutEndsSessions() throws Exception {
        Browser browser = new Browser();

        // 1. Entree BFF : redirection vers l'AS avec PKCE/state/nonce serveur.
        HttpResponse<String> loginRedirect = browser.get(BASE + "/bff/login?returnTo=/tableau");
        assertThat(loginRedirect.statusCode()).isEqualTo(302);
        String authorizeUrl = location(loginRedirect);
        assertThat(authorizeUrl).startsWith(BASE + "/oauth2/authorize")
                .contains("code_challenge=").contains("code_challenge_method=S256")
                .contains("state=").contains("nonce=");

        // 2. L'authorize non authentifie sauvegarde la requete et redirige vers le login AS.
        HttpResponse<String> unauthenticatedAuthorize = browser.get(authorizeUrl);
        assertThat(unauthenticatedAuthorize.statusCode()).isEqualTo(302);
        assertThat(location(unauthenticatedAuthorize)).contains("/login");

        // 3. Formulaire AS (mot de passe, aucun TOTP exige pour ce parent).
        HttpResponse<String> loginPage = browser.get(BASE + "/login");
        assertThat(loginPage.statusCode()).isEqualTo(200);
        String csrf = csrfFromHtml(loginPage.body());
        HttpResponse<String> loginPost = browser.postForm(BASE + "/login",
                "username=bff-parent@example.ml&password=ParentMotDePasse1!&_csrf=" + csrf, Map.of());
        assertThat(location(loginPost)).contains("/oauth2/authorize");

        // 4. Autorisation -> code emis vers le callback BFF (serveur a serveur ensuite).
        HttpResponse<String> authorize = browser.get(location(loginPost));
        assertThat(authorize.statusCode()).isEqualTo(302);
        String callbackUrl = location(authorize);
        assertThat(callbackUrl).startsWith(BASE + "/bff/login/callback?code=");

        // 5. Callback : echange code contre tokens cote serveur, session regeneree.
        HttpResponse<String> callback = browser.get(callbackUrl);
        assertThat(callback.statusCode()).isEqualTo(302);
        assertThat(location(callback)).isEqualTo("/tableau");
        assertThat(callback.body()).doesNotContain("eyJ");
        String sessionCookie = callback.headers().allValues("Set-Cookie").stream()
                .filter(c -> c.startsWith("JSESSIONID=")).findFirst().orElse("");
        assertThat(sessionCookie).as("cookie de session du callback").isNotEmpty()
                .contains("Secure").contains("HttpOnly").doesNotContain("Domain=");

        // 5. Session BFF : statut sans aucun token dans le corps.
        HttpResponse<String> session = browser.get(BASE + "/bff/session");
        assertThat(session.statusCode()).isEqualTo(200);
        assertThat(session.body()).contains(parentId.toString()).doesNotContain("eyJ");

        // 6. Logout sans CSRF : rejete.
        HttpResponse<String> logoutNoCsrf = browser.postForm(BASE + "/bff/logout", "", Map.of());
        assertThat(logoutNoCsrf.statusCode()).isEqualTo(403);

        // 7. Logout avec CSRF : session BFF terminee, redirection RP-initiated vers l'AS.
        String token = csrfFromJson(session.body());
        HttpResponse<String> logout = browser.postForm(BASE + "/bff/logout", "",
                Map.of("X-CSRF-TOKEN", token));
        assertThat(logout.statusCode()).isEqualTo(302);
        String providerLogout = location(logout);
        assertThat(providerLogout).startsWith(BASE + "/connect/logout")
                .contains("id_token_hint=").contains("post_logout_redirect_uri=");

        HttpResponse<String> providerLogoutResponse = browser.get(providerLogout);
        assertThat(providerLogoutResponse.statusCode()).isEqualTo(302);
        assertThat(location(providerLogoutResponse)).isEqualTo(BASE + "/bff/logout/done");
        assertThat(browser.get(BASE + "/bff/logout/done").statusCode()).isEqualTo(200);

        // 8. Sessions terminees : BFF repond 401, l'AS redirige vers le login.
        assertThat(browser.get(BASE + "/bff/session").statusCode()).isEqualTo(401);
        String authorizeAgain = BASE + "/oauth2/authorize?response_type=code&client_id=kalanblowso-bff"
                + "&redirect_uri=" + BASE + "/bff/login/callback&scope=openid&state=x&nonce=y";
        HttpResponse<String> afterLogout = browser.get(authorizeAgain);
        assertThat(afterLogout.statusCode()).isEqualTo(302);
        assertThat(location(afterLogout)).contains("/login");
    }

    @Test
    void shouldRejectCallbackWithWrongState() throws Exception {
        Browser browser = new Browser();
        HttpResponse<String> loginRedirect = browser.get(BASE + "/bff/login");
        assertThat(loginRedirect.statusCode()).isEqualTo(302);
        assertThat(queryParam(location(loginRedirect), "state")).isNotEmpty();

        HttpResponse<String> callback = browser.get(
                BASE + "/bff/login/callback?code=bidon&state=mauvais-etat");
        assertThat(callback.statusCode()).isEqualTo(400);
        assertThat(browser.get(BASE + "/bff/session").statusCode()).isEqualTo(401);
    }

    @Test
    void shouldReturn401OnBffMeWithoutSession() throws Exception {
        Browser browser = new Browser();
        HttpResponse<String> me = browser.get(BASE + "/bff/me");
        assertThat(me.statusCode()).isEqualTo(401);
        assertThat(me.body()).contains("\"authenticated\":false");
    }
}
