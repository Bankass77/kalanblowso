package ml.kalanblowso.identityaccess.adapter.in.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.infrastructure.config.security.TotpNotEnrolledException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.AuthenticationProvider;
import ml.kalanblowso.identityaccess.infrastructure.config.security.TotpAuthenticationToken;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Pages de connexion servies par l'authorization server embarque (topologie IA) :
 * formulaire mot de passe (traite par le filtre formLogin de la chaine AS) puis
 * defi TOTP. Apres succes TOTP, les autorites mot de passe et TOTP sont fusionnees
 * dans le contexte de session avant reprise de la requete d'autorisation sauvegardee.
 */
@RestController
public class LoginController {

    private final AuthenticationProvider totpProvider;
    private final RequestCache requestCache;
    private final HttpSessionSecurityContextRepository securityContextRepository =
            new HttpSessionSecurityContextRepository();

    public LoginController(@Qualifier("totpAuthenticationProvider") AuthenticationProvider totpProvider,
                           RequestCache requestCache) {
        this.totpProvider = totpProvider;
        this.requestCache = requestCache;
    }

    @GetMapping(value = "/login", produces = MediaType.TEXT_HTML_VALUE)
    public String loginPage(HttpServletRequest request) {
        return """
                <!DOCTYPE html>
                <html lang="fr"><head><meta charset="utf-8"><title>Kalanblowso - Connexion</title></head>
                <body><h1>Connexion</h1>
                <form method="post" action="/login">
                  <input type="hidden" name="_csrf" value="%s">
                  <label>Identifiant <input type="text" name="username" required></label>
                  <label>Mot de passe <input type="password" name="password" required></label>
                  <button type="submit">Se connecter</button>
                </form></body></html>
                """.formatted(csrfValue(request));
    }

    @GetMapping(value = "/login/totp", produces = MediaType.TEXT_HTML_VALUE)
    public String totpPage(HttpServletRequest request) {
        return """
                <!DOCTYPE html>
                <html lang="fr"><head><meta charset="utf-8"><title>Kalanblowso - Verification</title></head>
                <body><h1>Verification en deux etapes</h1>
                <form method="post" action="/login/totp">
                  <input type="hidden" name="_csrf" value="%s">
                  <label>Code de verification <input type="text" name="code" inputmode="numeric" autocomplete="one-time-code" required></label>
                  <button type="submit">Verifier</button>
                </form></body></html>
                """.formatted(csrfValue(request));
    }

    @PostMapping("/login/totp")
    public void submitTotp(@RequestParam String code, HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        AccountId accountId = current == null ? null : switch (current.getPrincipal()) {
            case AccountId id -> id;
            case String text -> AccountId.of(text);
            default -> null;
        };
        if (accountId == null) {
            response.sendRedirect("/login");
            return;
        }
        Authentication totpAuthentication;
        try {
            totpAuthentication = totpProvider.authenticate(new TotpAuthenticationToken(accountId, code));
        } catch (TotpNotEnrolledException e) {
            // Personnel IA-06 non enrole : l'enrolement (I3) est requis avant
            // tout code ; retour explicite plutot qu'un passage en force.
            response.sendRedirect("/login/totp?error=not-enrolled");
            return;
        } catch (BadCredentialsException e) {
            response.sendRedirect("/login/totp?error");
            return;
        }
        Set<org.springframework.security.core.GrantedAuthority> merged = new LinkedHashSet<>();
        merged.addAll(current.getAuthorities());
        merged.addAll(totpAuthentication.getAuthorities());
        Authentication mergedAuthentication = UsernamePasswordAuthenticationToken.authenticated(
                accountId, null, merged);
        SecurityContextHolder.getContext().setAuthentication(mergedAuthentication);
        securityContextRepository.saveContext(SecurityContextHolder.getContext(), request, response);

        var savedRequest = requestCache.getRequest(request, response);
        if (savedRequest != null) {
            requestCache.removeRequest(request, response);
            response.sendRedirect(savedRequest.getRedirectUrl());
        } else {
            response.sendRedirect("/");
        }
    }

    private String csrfValue(HttpServletRequest request) {
        CsrfToken token = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        return token == null ? "" : token.getToken();
    }
}
