package ml.kalanblowso.identityaccess.adapter.in.web.bff;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;

/**
 * BFF embarque (D-S3, tache I6) : le navigateur ne recoit jamais les tokens.
 * Login : PKCE + state/nonce conserves cote serveur, redirection vers l'AS.
 * Callback : echange du code serveur a serveur, tokens en session serveur,
 * session id regenere. Logout : invalidation de la session BFF puis
 * RP-initiated logout vers l'AS. Refresh : rotation a la demande sur
 * /bff/session quand l'access token expire ; un echec transitoire de l'IdP
 * (5xx/reseau) ne detruit pas la session, un refus (4xx) la termine.
 */
@RestController
@RequestMapping("/bff")
public class BffController {

    private static final Logger log = LoggerFactory.getLogger(BffController.class);
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final String KEY_VERIFIER = "bff.oauth.verifier";
    private static final String KEY_STATE = "bff.oauth.state";
    private static final String KEY_NONCE = "bff.oauth.nonce";
    private static final String KEY_RETURN_TO = "bff.oauth.returnTo";
    private static final String KEY_ACCESS = "bff.accessToken";
    private static final String KEY_REFRESH = "bff.refreshToken";
    private static final String KEY_ID = "bff.idToken";
    private static final String KEY_SUB = "bff.sub";

    private final String baseUrl;
    private final String serverBaseUrl;
    private final String clientId;
    private final String clientSecret;
    private final RestClient restClient = RestClient.create();

    public BffController(
            @Value("${app.bff.base-url:http://localhost:8080}") String baseUrl,
            @Value("${app.bff.server-base-url:${app.security.issuer-uri:http://localhost:8080}}") String serverBaseUrl,
            @Value("${app.bff.client-id:kalanblowso-bff}") String clientId,
            @Value("${app.bff.client-secret:}") String clientSecret) {
        this.baseUrl = baseUrl;
        this.serverBaseUrl = serverBaseUrl;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
    }

    @GetMapping("/login")
    public ResponseEntity<Void> login(
            @RequestParam(required = false) String returnTo, HttpServletRequest request) {
        String verifier = randomToken();
        String state = randomToken();
        String nonce = randomToken();
        HttpSession session = request.getSession(true);
        session.setAttribute(KEY_VERIFIER, verifier);
        session.setAttribute(KEY_STATE, state);
        session.setAttribute(KEY_NONCE, nonce);
        session.setAttribute(KEY_RETURN_TO, sanitizeReturnTo(returnTo));
        String authorizeUrl = baseUrl + "/oauth2/authorize?response_type=code"
                + "&client_id=" + enc(clientId)
                + "&redirect_uri=" + enc(baseUrl + "/bff/login/callback")
                + "&scope=openid"
                + "&state=" + enc(state)
                + "&nonce=" + enc(nonce)
                + "&code_challenge=" + enc(pkceChallenge(verifier))
                + "&code_challenge_method=S256";
        return ResponseEntity.status(302).location(URI.create(authorizeUrl)).build();
    }

    @GetMapping("/login/callback")
    public ResponseEntity<String> callback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String error,
            HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        String expectedState = session == null ? null : (String) session.getAttribute(KEY_STATE);
        String verifier = session == null ? null : (String) session.getAttribute(KEY_VERIFIER);
        String returnTo = session == null ? "/" : (String) session.getAttribute(KEY_RETURN_TO);
        if (session != null) {
            // Usage unique du state, quel que soit le sort du callback.
            session.removeAttribute(KEY_STATE);
            session.removeAttribute(KEY_VERIFIER);
            session.removeAttribute(KEY_NONCE);
            session.removeAttribute(KEY_RETURN_TO);
        }
        if (error != null || code == null || expectedState == null || !expectedState.equals(state)
                || verifier == null) {
            return ResponseEntity.status(400).contentType(MediaType.TEXT_PLAIN)
                    .body("Callback OAuth invalide.");
        }
        JsonNode tokens;
        try {
            tokens = exchangeToken(Map.of(
                    "grant_type", "authorization_code",
                    "code", code,
                    "redirect_uri", baseUrl + "/bff/login/callback",
                    "code_verifier", verifier));
        } catch (RestClientResponseException e) {
            log.warn("BFF echange de code refuse status={}", e.getStatusCode().value());
            return ResponseEntity.status(401).contentType(MediaType.TEXT_PLAIN)
                    .body("Echange de code refuse.");
        } catch (RuntimeException e) {
            log.warn("BFF echange de code impossible type={}", e.getClass().getSimpleName());
            return ResponseEntity.status(502).contentType(MediaType.TEXT_PLAIN)
                    .body("Provider injoignable.");
        }
        storeTokens(session, tokens);
        // Anti-fixation : nouvel id de session apres authentification complete.
        request.changeSessionId();
        return ResponseEntity.status(302).location(URI.create(sanitizeReturnTo(returnTo))).build();
    }

    @GetMapping("/session")
    public ResponseEntity<Map<String, Object>> sessionStatus(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        String accessToken = session == null ? null : (String) session.getAttribute(KEY_ACCESS);
        if (accessToken == null) {
            return ResponseEntity.status(401).body(Map.of("authenticated", false));
        }
        if (isExpired(accessToken)) {
            ResponseEntity<Map<String, Object>> refreshFailure = tryRefresh(session, request);
            if (refreshFailure != null) {
                return refreshFailure;
            }
        }
        return ResponseEntity.ok(Map.of(
                "authenticated", true,
                "sub", String.valueOf(session.getAttribute(KEY_SUB)),
                "csrfToken", csrfValue(request)));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        String idToken = session == null ? null : (String) session.getAttribute(KEY_ID);
        if (session != null) {
            session.invalidate();
        }
        String done = baseUrl + "/bff/logout/done";
        if (idToken == null) {
            return ResponseEntity.status(302).location(URI.create(done)).build();
        }
        String logoutUrl = baseUrl + "/connect/logout?id_token_hint=" + enc(idToken)
                + "&post_logout_redirect_uri=" + enc(done);
        return ResponseEntity.status(302).location(URI.create(logoutUrl)).build();
    }

    @GetMapping("/logout/done")
    public ResponseEntity<String> logoutDone() {
        return ResponseEntity.ok().contentType(MediaType.TEXT_PLAIN).body("Déconnecté.");
    }

    record ResolvedToken(String accessToken, ResponseEntity<?> error) {
        boolean valid() { return accessToken != null; }
    }

    ResolvedToken resolveAccessToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        String accessToken = session == null ? null : (String) session.getAttribute(KEY_ACCESS);
        if (accessToken == null) {
            return new ResolvedToken(null, ResponseEntity.status(401).body(Map.of("authenticated", false)));
        }
        if (isExpired(accessToken)) {
            ResponseEntity<Map<String, Object>> refreshFailure = tryRefresh(session, request);
            if (refreshFailure != null) {
                return new ResolvedToken(null, refreshFailure);
            }
            accessToken = (String) session.getAttribute(KEY_ACCESS);
        }
        if (accessToken == null) {
            return new ResolvedToken(null, ResponseEntity.status(401).body(Map.of("authenticated", false)));
        }
        return new ResolvedToken(accessToken, null);
    }

    /** @return une reponse d'echec a renvoyer, ou null si le refresh a reussi. */
    private ResponseEntity<Map<String, Object>> tryRefresh(HttpSession session, HttpServletRequest request) {
        String refreshToken = (String) session.getAttribute(KEY_REFRESH);
        if (refreshToken == null) {
            session.invalidate();
            return ResponseEntity.status(401).body(Map.of("authenticated", false));
        }
        try {
            JsonNode tokens = exchangeToken(Map.of(
                    "grant_type", "refresh_token",
                    "refresh_token", refreshToken));
            storeTokens(session, tokens);
            return null;
        } catch (RestClientResponseException e) {
            int status = e.getStatusCode().value();
            log.warn("BFF refresh refuse status={}", status);
            if (status >= 500) {
                // Echec transitoire de l'IdP : la session BFF survit (phase 2).
                return ResponseEntity.status(503).body(Map.of(
                        "authenticated", true, "refreshUnavailable", true,
                        "csrfToken", csrfValue(request)));
            }
            session.invalidate();
            return ResponseEntity.status(401).body(Map.of("authenticated", false));
        } catch (RuntimeException e) {
            log.warn("BFF refresh impossible type={}", e.getClass().getSimpleName());
            return ResponseEntity.status(503).body(Map.of(
                    "authenticated", true, "refreshUnavailable", true,
                    "csrfToken", csrfValue(request)));
        }
    }

    private JsonNode exchangeToken(Map<String, String> form) {
        StringBuilder body = new StringBuilder();
        form.forEach((name, value) -> {
            if (!body.isEmpty()) {
                body.append('&');
            }
            body.append(enc(name)).append('=').append(enc(value));
        });
        String basic = Base64.getEncoder().encodeToString(
                (clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));
        return restClient.post()
                .uri(serverBaseUrl + "/oauth2/token")
                .header(HttpHeaders.AUTHORIZATION, "Basic " + basic)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(body.toString())
                .retrieve()
                .body(JsonNode.class);
    }

    private void storeTokens(HttpSession session, JsonNode tokens) {
        session.setAttribute(KEY_ACCESS, tokens.get("access_token").asString());
        JsonNode refresh = tokens.get("refresh_token");
        session.setAttribute(KEY_REFRESH, refresh == null ? null : refresh.asString());
        JsonNode idToken = tokens.get("id_token");
        String id = idToken == null ? null : idToken.asString();
        session.setAttribute(KEY_ID, id);
        session.setAttribute(KEY_SUB, id == null ? null : payloadClaim(id, "sub"));
    }

    private boolean isExpired(String jwt) {
        JsonNode payload = payload(jwt);
        return payload != null && payload.has("exp")
                && payload.get("exp").asLong() <= Instant.now().getEpochSecond();
    }

    private String payloadClaim(String jwt, String claim) {
        JsonNode payload = payload(jwt);
        JsonNode value = payload == null ? null : payload.get(claim);
        return value == null ? null : value.asString();
    }

    private JsonNode payload(String jwt) {
        try {
            String[] parts = jwt.split("\\.");
            if (parts.length < 2) {
                return null;
            }
            byte[] decoded = Base64.getUrlDecoder().decode(parts[1]);
            return JSON.readTree(decoded);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String csrfValue(HttpServletRequest request) {
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        return token == null ? "" : token.getToken();
    }

    static String sanitizeReturnTo(String returnTo) {
        if (returnTo == null || !returnTo.startsWith("/") || returnTo.startsWith("//")
                || returnTo.contains("://") || containsUnsafeChar(returnTo)) {
            return "/";
        }
        return returnTo;
    }

    private static boolean containsUnsafeChar(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' || Character.isISOControl(c)) {
                return true;
            }
        }
        return false;
    }

    private static String randomToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String pkceChallenge(String verifier) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(verifier.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
