package ml.kalanblowso.identityaccess.infrastructure.config;

import com.nimbusds.jose.jwk.source.RemoteJWKSet;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import ml.kalanblowso.identityaccess.application.port.output.TotpCredentialRepository;
import ml.kalanblowso.identityaccess.application.usecases.AuthenticateAccountUseCase;
import ml.kalanblowso.identityaccess.application.usecases.VerifyTotpUseCase;
import ml.kalanblowso.identityaccess.infrastructure.config.security.AccountPasswordAuthenticationProvider;
import ml.kalanblowso.identityaccess.infrastructure.config.security.TotpAuthenticationProvider;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.authorization.EnableMultiFactorAuthentication;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;

import java.net.URI;



/**
 * Chaines de securite du monolithe (slice Resource Server, D-S1/D-S2) :
 * - API `/api/**` : Bearer JWT stateless, validation signature + issuer +
 *   audience, defaut deny (401 JSON-equivalent sans redirection, 403 si refuse).
 * - Tout le reste : deny, sauf /error et /actuator/health.
 * La chaine authorization-server (I5) prendra l'ordre 1.
 */
@Configuration
@EnableWebSecurity
@EnableMultiFactorAuthentication(authorities = {})
public class SecurityConfig {

    public static final String API_AUDIENCE = "kalanblowso-api";

    /** Premier facteur (mot de passe, I2) : emet FACTOR_PASSWORD. */
    @Bean
    public AuthenticationProvider accountPasswordAuthenticationProvider(AuthenticateAccountUseCase authenticateUseCase) {
        return new AccountPasswordAuthenticationProvider(authenticateUseCase);
    }

    /** Second facteur TOTP (I3/I4) : emet FACTOR_TOTP, refuse le rejeu. */
    @Bean
    public AuthenticationProvider totpAuthenticationProvider(VerifyTotpUseCase verifyTotpUseCase,
                                                             TotpCredentialRepository totpCredentialRepository) {
        return new TotpAuthenticationProvider(verifyTotpUseCase, totpCredentialRepository);
    }

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${app.security.issuer-uri:http://localhost:8080}") String issuerUri,
            @Value("${app.security.audience:" + API_AUDIENCE + "}") String audience) {
        // RemoteJWKSet ne telecharge le JWKS qu'au premier usage (pas de discovery
        // bloquante au demarrage, l'AS est embarque dans la meme application).
        // Le chemin /oauth2/jwks est le defaut Spring Authorization Server (verifie en I5).
        try {
            RemoteJWKSet<SecurityContext> remoteJwkSet = new RemoteJWKSet<>(
                    URI.create(issuerUri).resolve("/oauth2/jwks").toURL());
            NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSource(remoteJwkSet).build();
            decoder.setJwtValidator(jwtValidator(issuerUri, audience));
            return decoder;
        } catch (Exception e) {
            throw new IllegalStateException("URL JWKS invalide pour l'issuer " + issuerUri, e);
        }
    }

    /** Validateur issuer (framework) + audience applicative explicite (D-S1). */
    public static OAuth2TokenValidator<Jwt> jwtValidator(String issuer, String audience) {
        OAuth2TokenValidator<Jwt> audienceValidator = token -> {
            if (token.getAudience() != null && token.getAudience().contains(audience)) {
                return OAuth2TokenValidatorResult.success();
            }
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token", "L'audience du token est invalide", null));
        };
        return new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer), audienceValidator);
    }

    @Bean
    @Order(2)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http, JwtDecoder jwtDecoder) throws Exception {
        http
                .securityMatcher("/api/**")
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .jwt(jwt -> jwt.decoder(jwtDecoder))
                        .authenticationEntryPoint(new BearerTokenAuthenticationEntryPoint()));
        return http.build();
    }

    @Bean
    @Order(3)
    public SecurityFilterChain denyByDefaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/actuator/health", "/error").permitAll()
                        .anyRequest().denyAll());
        return http.build();
    }
}
