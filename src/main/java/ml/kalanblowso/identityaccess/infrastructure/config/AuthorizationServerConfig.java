package ml.kalanblowso.identityaccess.infrastructure.config;

import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.application.port.output.SigningKeyRing;
import ml.kalanblowso.identityaccess.application.service.MfaPolicy;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.infrastructure.config.security.TotpAuthenticationProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.token.DelegatingOAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.JwtGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2AccessTokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2RefreshTokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Authorization Server embarque (IA-01/IA-05, tache I5) :
 * - cles de signature persistantes hors base via {@link SigningKeyRing} ;
 * - clients/autorisations/consents JDBC (schema Liquibase 010-012) ;
 * - access token 15 min / refresh 7 jours a rotation (IA-10) portes par les
 *   TokenSettings du client BFF (voir BffClientSeeder) ;
 * - claims D-S1 via le customizer (roles/perimeters/audience si access token,
 *   auth_time/acr/amr si ID token, aucune donnee civile) ;
 * - gate MFA avant l'endpoint d'autorisation : aucun code emis sur le seul
 *   facteur mot de passe quand la politique l'exige (redirige vers /login/totp).
 * Le JwtDecoder du resource server reste celui de {@link SecurityConfig}
 * (validation audience) branche sur le meme JWKSource.
 */
@Configuration
public class AuthorizationServerConfig {

    @Bean
    public JWKSource<SecurityContext> jwkSource(SigningKeyRing signingKeyRing) {
        return (jwkSelector, context) -> jwkSelector.select(
                new com.nimbusds.jose.jwk.JWKSet(signingKeyRing.publishedKeys().stream()
                        .map(k -> (com.nimbusds.jose.jwk.JWK) k).toList()));
    }

    @Bean
    public JwtEncoder jwtEncoder(JWKSource<SecurityContext> jwkSource) {
        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean
    public RegisteredClientRepository registeredClientRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcRegisteredClientRepository(jdbcTemplate);
    }

    @Bean
    public OAuth2AuthorizationService authorizationService(
            JdbcTemplate jdbcTemplate, RegisteredClientRepository registeredClientRepository) {
        JdbcOAuth2AuthorizationService service =
                new JdbcOAuth2AuthorizationService(jdbcTemplate, registeredClientRepository);
        // Lecture JDBC : le PTV par defaut du mapper SAS refuse les types emis
        // par le JwtGenerator pour nos claims customises (aud/amr en
        // ImmutableCollections$List12, auth_time en Long). Row mapper de
        // lecture seul (l'ecriture reste le mapper SAS par defaut), PTV
        // elargi aux paquets presentes dans les blobs oauth2_authorization
        // (ecrits par ce meme serveur, base de confiance).
        service.setAuthorizationRowMapper(
                new JdbcOAuth2AuthorizationService.JsonMapperOAuth2AuthorizationRowMapper(
                        registeredClientRepository, oauth2JsonMapper()));
        return service;
    }

    private tools.jackson.databind.json.JsonMapper oauth2JsonMapper() {
        // Les modules Security ajoutent leurs allowances a ce builder :
        // on y ajoute les types emis par nos claims customises D-S1
        // (listes immuables du JwtClaimsSet, auth_time en Long).
        var ptvBuilder = tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator.builder()
                .allowIfSubType("java.util.ImmutableCollections$List12")
                .allowIfSubType("java.util.ImmutableCollections$ListN")
                .allowIfSubType(Long.class);
        return tools.jackson.databind.json.JsonMapper.builder()
                .addModules(org.springframework.security.jackson.SecurityJacksonModules
                        .getModules(getClass().getClassLoader(), ptvBuilder))
                .build();
    }

    @Bean
    public OAuth2AuthorizationConsentService authorizationConsentService(
            JdbcTemplate jdbcTemplate, RegisteredClientRepository registeredClientRepository) {
        return new JdbcOAuth2AuthorizationConsentService(jdbcTemplate, registeredClientRepository);
    }

    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> authorizationTokenCustomizer(
            RoleAssignmentRepository roleAssignmentRepository,
            ml.kalanblowso.identityaccess.application.port.output.AccountRepository accountRepository,
            Clock clock) {
        return context -> {
            context.getJwsHeader().algorithm(SignatureAlgorithm.RS256);
            Authentication authentication = context.getPrincipal();
            // Apres relecture JDBC (refresh), le principal peut revenir en String.
            AccountId accountId = authentication == null ? null : switch (authentication.getPrincipal()) {
                case AccountId id -> id;
                case String text -> AccountId.of(text);
                default -> null;
            };
            if (accountId == null) {
                throw new IllegalStateException("Authentification de compte non reconnue");
            }
            // Compte desactive ou inconnu : aucun nouveau token (effet au
            // plus tard au refresh suivant, delai IA-10 via l'expiration).
            boolean accountActive = accountRepository.findById(accountId)
                    .map(a -> a.status() == ml.kalanblowso.identityaccess.domain.model.AccountStatus.ACTIVE)
                    .orElse(false);
            if (!accountActive) {
                throw new org.springframework.security.oauth2.core.OAuth2AuthenticationException(
                        new org.springframework.security.oauth2.core.OAuth2Error(
                                "invalid_grant", "Compte inactif ou inconnu", null));
            }
            if (OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                LocalDate today = LocalDate.now(clock);
                var active = roleAssignmentRepository.findByAccountId(accountId).stream()
                        .filter(a -> a.covers(a.scopeType(), a.scopeId(), today))
                        .toList();
                context.getClaims().audience(List.of(SecurityConfig.API_AUDIENCE));
                if (!active.isEmpty()) {
                    context.getClaims()
                            .claim("roles", active.stream().map(a -> a.role()).distinct().sorted().toList())
                            .claim("perimeters", active.stream()
                                    .map(a -> a.scopeType() + ":" + a.scopeId())
                                    .distinct().sorted().toList());
                }
            } else if (OidcParameterNames.ID_TOKEN.equals(context.getTokenType().getValue())) {
                boolean totp = authentication.getAuthorities().stream()
                        .anyMatch(a -> TotpAuthenticationProvider.FACTOR_TOTP.equals(a.getAuthority()));
                // auth_time laisse au JwtGenerator SAS (Instant/Date natif,
                // round-trip JDBC et refresh inclus) ; acr/amr sont derives
                // des autorites de facteur (I4) presentes dans l'authentication.
                context.getClaims()
                        .claim("acr", totp ? "urn:kalanblowso:acr:totp" : "urn:kalanblowso:acr:password")
                        .claim("amr", totp ? List.of("pwd", "otp") : List.of("pwd"));
            }
        };
    }

    @Bean
    public JwtGenerator jwtGenerator(JwtEncoder jwtEncoder,
                                     OAuth2TokenCustomizer<JwtEncodingContext> tokenCustomizer) {
        JwtGenerator generator = new JwtGenerator(jwtEncoder);
        generator.setJwtCustomizer(tokenCustomizer);
        return generator;
    }

    @Bean
    public OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator(JwtGenerator jwtGenerator) {
        return new DelegatingOAuth2TokenGenerator(
                jwtGenerator, new OAuth2AccessTokenGenerator(), new OAuth2RefreshTokenGenerator());
    }

    @Bean
    public AuthorizationServerSettings authorizationServerSettings(
            @Value("${app.security.issuer-uri:http://localhost:8080}") String issuerUri) {
        return AuthorizationServerSettings.builder().issuer(issuerUri).build();
    }

    /**
     * Manager explicite de la chaine login : providers I2/I4 uniquement, pour
     * qu'aucun provider auto-configure (utilisateur memoire genere) ne
     * intercepte l'authentification par formulaire.
     */
    @Bean
    public org.springframework.security.authentication.AuthenticationManager authorizationServerAuthenticationManager(
            @Qualifier("accountPasswordAuthenticationProvider")
            AuthenticationProvider passwordProvider,
           @Qualifier("totpAuthenticationProvider")
           AuthenticationProvider totpProvider) {
        return new ProviderManager(
                List.of(passwordProvider, totpProvider));
    }

    @Bean
    public RequestCache httpSessionRequestCache() {
        return new HttpSessionRequestCache();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(
            HttpSecurity http,
            RegisteredClientRepository registeredClientRepository,
            OAuth2AuthorizationService authorizationService,
            OAuth2AuthorizationConsentService authorizationConsentService,
            OAuth2TokenGenerator<? extends OAuth2Token> tokenGenerator,
            AuthorizationServerSettings authorizationServerSettings,
            MfaPolicy mfaPolicy,
            RequestCache requestCache) throws Exception {
        OAuth2AuthorizationServerConfigurer configurer = new OAuth2AuthorizationServerConfigurer();
        RequestMatcher endpointsMatcher = configurer.getEndpointsMatcher();
        RequestMatcher authorizationEndpointMatcher = request ->
                authorizationServerSettings.getAuthorizationEndpoint()
                        .equals(request.getRequestURI().substring(request.getContextPath().length()));
        http.securityMatcher(endpointsMatcher)
                .requestCache(cache -> cache.requestCache(requestCache))
                .csrf(csrf -> csrf.ignoringRequestMatchers(endpointsMatcher))
                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
                .exceptionHandling(exceptions -> exceptions.defaultAuthenticationEntryPointFor(
                        new LoginUrlAuthenticationEntryPoint("/login"),
                        new MediaTypeRequestMatcher(MediaType.TEXT_HTML)))
                .with(configurer, as -> as
                        .oidc(Customizer.withDefaults())
                        .registeredClientRepository(registeredClientRepository)
                        .authorizationService(authorizationService)
                        .authorizationConsentService(authorizationConsentService)
                        .tokenGenerator(tokenGenerator)
                        .authorizationServerSettings(authorizationServerSettings))
                // Juste apres le chargement du contexte de session, donc avant
                // tout endpoint OAuth2/OIDC de la chaine (Security 7.2 n'enregistre
                // plus l'ordre d'OAuth2AuthorizationEndpointFilter pour addFilterBefore).
                .addFilterAfter(new MfaGateFilter(mfaPolicy, requestCache, authorizationEndpointMatcher),
                        SecurityContextHolderFilter.class);
        return http.build();
    }

    /**
     * Chaine des pages de connexion serviees par l'AS embarque (/login,
     * defi TOTP) : formLogin avec les providers I4 (mot de passe puis TOTP
     * via LoginController), CSRF actif, acces libre a ces seules pages.
     */
    @Bean
    @Order(2)
    public SecurityFilterChain loginSecurityFilterChain(
            HttpSecurity http, RequestCache requestCache,
           AuthenticationManager authenticationManager) throws Exception {
        http.authenticationManager(authenticationManager)
                .securityMatcher("/login", "/login/**")
                .requestCache(cache -> cache.requestCache(requestCache))
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
                // Regeneration explicite de l'id de session apres authentification
                // (anti-fixation). Ne pas retirer : requis par les tests et la securite.
                .sessionManagement(session -> session.sessionFixation().changeSessionId())
                .formLogin(form -> form.loginPage("/login").permitAll()
                        .successHandler((request, response, authentication) -> {
                            if (request.getSession(false) != null) {
                                request.changeSessionId();
                            }
                            var savedRequest = requestCache.getRequest(request, response);
                            if (savedRequest != null) {
                                requestCache.removeRequest(request, response);
                                response.sendRedirect(savedRequest.getRedirectUrl());
                            } else {
                                response.sendRedirect(request.getContextPath() + "/");
                            }
                        }));
        return http.build();
    }

    /**
     * Chaine BFF navigateur (D-S3) : endpoints /bff/** avec session et CSRF
     * cookie (SPA). Separee de /login pour ne pas alterer la protection
     * fixation de session du flux d'authentification.
     */
    @Bean
    @Order(3)
    public SecurityFilterChain bffSecurityFilterChain(HttpSecurity http) throws Exception {
        org.springframework.security.web.csrf.CookieCsrfTokenRepository csrfRepo =
                org.springframework.security.web.csrf.CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfRepo.setHeaderName("X-CSRF-TOKEN");
        org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler csrfHandler =
                new org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler();
        http
                .securityMatcher("/bff/**")
                .csrf(csrf -> csrf.csrfTokenRepository(csrfRepo).csrfTokenRequestHandler(csrfHandler))
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll());
        return http.build();
    }

    /**
     * Bloque l'emission d'un code tant que le facteur exige par la politique
     * (MfaPolicy : personnel IA-06, enroles IA-07) n'est pas satisfait.
     */
    static class MfaGateFilter extends OncePerRequestFilter {

        private final MfaPolicy mfaPolicy;
        private final RequestCache requestCache;
        private final RequestMatcher authorizationEndpointMatcher;

        MfaGateFilter(MfaPolicy mfaPolicy, RequestCache requestCache,
                      RequestMatcher authorizationEndpointMatcher) {
            this.mfaPolicy = mfaPolicy;
            this.requestCache = requestCache;
            this.authorizationEndpointMatcher = authorizationEndpointMatcher;
        }

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                        FilterChain filterChain) throws ServletException, IOException {
            Authentication original = SecurityContextHolder.getContext().getAuthentication();
            Authentication authentication = original;
            // Le principal persiste dans oauth2_authorization (JDBC) doit etre
            // une String : le deserialiseur SAS ne deplie pas le wrapper de
            // type Jackson d'un principal record AccountId. Conversion ici,
            // a la frontiere AS ; le sub reste l'UUID du compte (IA-03).
            // L'authentification d'origine est restauree en sortie : la
            // conversion ne doit pas persister dans la session (les chaines
            // suivantes, login/TOTP, attendent un principal AccountId).
            boolean converted = false;
            try {
                if (authentication != null && authentication.isAuthenticated()
                        && authentication.getPrincipal() instanceof AccountId accountId) {
                    var token = org.springframework.security.authentication.UsernamePasswordAuthenticationToken
                            .authenticated(accountId.toString(), null, authentication.getAuthorities());
                    token.setDetails(authentication.getDetails());
                    SecurityContextHolder.getContext().setAuthentication(token);
                    authentication = token;
                    converted = true;
                }
                if (!authorizationEndpointMatcher.matches(request)) {
                    filterChain.doFilter(request, response);
                    return;
                }
                if (authentication != null && authentication.isAuthenticated()
                        && authentication.getPrincipal() instanceof String accountText) {
                    AccountId accountId = AccountId.of(accountText);
                    boolean required = mfaPolicy.isTotpRequired(accountId);
                    boolean satisfied = mfaPolicy.isSatisfied(authentication, accountId);
                    // Evenement de securite : identifiant minimal, aucun secret/token.
                    org.slf4j.LoggerFactory.getLogger(MfaGateFilter.class).info(
                            "AS authorize sub={} totpRequired={} totpSatisfied={} authorities={}",
                            accountId, required, satisfied, authentication.getAuthorities());
                    if (!satisfied) {
                        requestCache.saveRequest(request, response);
                        response.sendRedirect(request.getContextPath() + "/login/totp");
                        return;
                    }
                }
                filterChain.doFilter(request, response);
            } finally {
                if (converted) {
                    SecurityContextHolder.getContext().setAuthentication(original);
                }
            }
        }
    }
}
