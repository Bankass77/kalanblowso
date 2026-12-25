package ml.kalanblowso.identityaccess.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Arrays;
import java.util.UUID;

/**
 * Enregistre le client BFF (confidentiel) dans le depot JDBC au demarrage,
 * depuis la configuration (jamais de secret dans les changelogs).
 * Parametres IA-10 : access token 15 min, refresh 7 jours a rotation.
 */
@Component
public class BffClientSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BffClientSeeder.class);

    private final RegisteredClientRepository registeredClientRepository;
    private final PasswordEncoder passwordEncoder;
    private final String clientId;
    private final String clientSecret;
    private final String redirectUris;
    private final String postLogoutRedirectUris;

    public BffClientSeeder(RegisteredClientRepository registeredClientRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.bff.client-id:kalanblowso-bff}") String clientId,
                           @Value("${app.bff.client-secret:}") String clientSecret,
                           @Value("${app.bff.redirect-uris:}") String redirectUris,
                           @Value("${app.bff.post-logout-redirect-uris:}") String postLogoutRedirectUris) {
        this.registeredClientRepository = registeredClientRepository;
        this.passwordEncoder = passwordEncoder;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUris = redirectUris;
        this.postLogoutRedirectUris = postLogoutRedirectUris;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (clientSecret == null || clientSecret.isBlank() || redirectUris == null || redirectUris.isBlank()) {
            log.warn("Client BFF non enregistre : app.bff.client-secret / redirect-uris absents");
            return;
        }
        try {
            if (registeredClientRepository.findByClientId(clientId) != null) {
                return;
            }
        } catch (org.springframework.dao.DataAccessException e) {
            // Schema OAuth2 absent (contextes de test sans les tables JDBC) :
            // le client BFF sera enregistre au demarrage sur une base migree.
            log.warn("Schema OAuth2 JDBC absent : client BFF non enregistre dans ce contexte");
            return;
        }
        RegisteredClient.Builder builder = RegisteredClient
                .withId(UUID.randomUUID().toString())
                .clientId(clientId)
                .clientSecret(passwordEncoder.encode(clientSecret))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .scope("openid")
                .clientSettings(ClientSettings.builder()
                        .requireAuthorizationConsent(false)
                        .requireProofKey(true)
                        .build())
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofMinutes(15))
                        .refreshTokenTimeToLive(Duration.ofDays(7))
                        .reuseRefreshTokens(false)
                        .build());
        Arrays.stream(redirectUris.split(","))
                .map(String::trim)
                .filter(uri -> !uri.isBlank())
                .forEach(builder::redirectUri);
        if (postLogoutRedirectUris != null && !postLogoutRedirectUris.isBlank()) {
            Arrays.stream(postLogoutRedirectUris.split(","))
                    .map(String::trim)
                    .filter(uri -> !uri.isBlank())
                    .forEach(builder::postLogoutRedirectUri);
        }
        registeredClientRepository.save(builder.build());
        log.info("Client BFF {} enregistre", clientId);
    }
}
