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
        boolean error = request.getParameter("error") != null;
        boolean forgot = request.getParameter("forgot") != null;
        String messageBlock = "";
        if (error) {
            messageBlock = "<p class=\"error\" role=\"alert\">Identifiant ou mot de passe incorrect</p>";
        } else if (forgot) {
            messageBlock = "<p class=\"info\" role=\"status\">Mot de passe oublié : élève, contactez le parent ou le secrétariat ; parent/enseignant/administration, utilisez votre e-mail de contact.</p>";
        }
        return """
                <!DOCTYPE html>
                <html lang="fr"><head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>KalanBlow - Connexion</title>
                  <style>
                    *{box-sizing:border-box}body{margin:0;font-family:Arial,Helvetica,sans-serif;background:#f5f7fb;color:#1a1a1a}
                    .page{min-height:100vh;display:flex}
                    .left{flex:1;background:#1f5eff;color:#fff;padding:48px 40px;display:flex;flex-direction:column;justify-content:center}
                    .left h1{margin:0 0 12px;font-size:40px}.left p{margin:0 0 24px;font-size:20px;max-width:420px}
                    .profiles{list-style:none;padding:0;margin:0;display:grid;gap:10px;max-width:320px}
                    .profiles li{background:rgba(255,255,255,.14);padding:12px 14px;border-radius:8px}
                    .right{flex:1;display:flex;align-items:center;justify-content:center;padding:32px}
                    .card{width:100%%;max-width:420px;background:#fff;border:1px solid #e5e7eb;border-radius:12px;padding:28px;box-shadow:0 2px 8px rgba(0,0,0,.04)}
                    .card h2{margin:0 0 20px;font-size:28px;color:#1f5eff}
                    label{display:block;margin-bottom:14px;font-size:14px;font-weight:600}
                    input{width:100%%;margin-top:6px;padding:12px;border:1px solid #cfd7e3;border-radius:8px;font-size:15px}
                    button{width:100%%;min-height:44px;padding:12px;background:#1f5eff;color:#fff;border:none;border-radius:8px;font-size:16px;cursor:pointer}
                    .forgot{display:inline-block;margin-top:14px;color:#1f5eff;text-decoration:none;font-size:14px}
                    .error{background:#fdecea;color:#b42318;padding:10px 12px;border-radius:8px;margin:0 0 14px;font-size:14px}
                    .info{background:#eef4ff;color:#1a3a7a;padding:10px 12px;border-radius:8px;margin:0 0 14px;font-size:14px}
                    @media(max-width:800px){.page{flex-direction:column}.left{padding:32px 24px}.left h1{font-size:32px}}
                  </style>
                </head>
                <body>
                  <div class="page">
                    <section class="left" aria-label="Présentation">
                      <h1>KalanBlow</h1>
                      <p>Toute la vie scolaire au même endroit</p>
                      <ul class="profiles">
                        <li>Élèves</li>
                        <li>Parents</li>
                        <li>Enseignants</li>
                        <li>Administration</li>
                      </ul>
                    </section>
                    <section class="right" aria-label="Connexion">
                      <div class="card">
                        <h2>Se connecter</h2>
                        %s
                        <form method="post" action="/login">
                          <input type="hidden" name="_csrf" value="%s">
                          <label>E-mail ou matricule
                            <input type="text" name="username" autocomplete="username" required>
                          </label>
                          <label>Mot de passe
                            <input type="password" name="password" autocomplete="current-password" required>
                          </label>
                          <button type="submit">Se connecter</button>
                        </form>
                        <a class="forgot" href="/login?forgot">Mot de passe oublié ?</a>
                      </div>
                    </section>
                  </div>
                </body></html>
                """.formatted(messageBlock, csrfValue(request));
    }

    @GetMapping(value = "/login/totp", produces = MediaType.TEXT_HTML_VALUE)
    public String totpPage(HttpServletRequest request) {
        boolean error = request.getParameter("error") != null;
        boolean notEnrolled = request.getParameter("not-enrolled") != null;
        String message = notEnrolled
                ? "<p class=\"error\" role=\"alert\">Votre compte n'est pas encore enrôlé pour la vérification en deux étapes. Contactez l'administration.</p>"
                : (error ? "<p class=\"error\" role=\"alert\">Code de vérification incorrect.</p>" : "");
        return """
                <!DOCTYPE html>
                <html lang="fr"><head>
                  <meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>KalanBlow - Vérification</title>
                  <style>
                    *{box-sizing:border-box}body{margin:0;font-family:Arial,Helvetica,sans-serif;background:#f5f7fb;color:#1a1a1a;min-height:100vh;display:flex;align-items:center;justify-content:center;padding:24px}
                    .card{width:100%%;max-width:420px;background:#fff;border:1px solid #e5e7eb;border-radius:12px;padding:28px}
                    h1{margin:0 0 16px;font-size:28px;color:#1f5eff}p{margin:0 0 16px;color:#444}
                    label{display:block;margin-bottom:14px;font-size:14px;font-weight:600}
                    input{width:100%%;margin-top:6px;padding:12px;border:1px solid #cfd7e3;border-radius:8px;font-size:15px}
                    button{width:100%%;min-height:44px;padding:12px;background:#1f5eff;color:#fff;border:none;border-radius:8px;font-size:16px;cursor:pointer}
                    .error{background:#fdecea;color:#b42318;padding:10px 12px;border-radius:8px;margin:0 0 14px;font-size:14px}
                  </style>
                </head>
                <body><div class="card">
                  <h1>Vérification en deux étapes</h1>
                  <p>Saisissez le code de votre application d'authentification.</p>
                  %s
                  <form method="post" action="/login/totp">
                    <input type="hidden" name="_csrf" value="%s">
                    <label>Code de vérification
                      <input type="text" name="code" inputmode="numeric" autocomplete="one-time-code" required>
                    </label>
                    <button type="submit">Vérifier</button>
                  </form>
                </div></body></html>
                """.formatted(message, csrfValue(request));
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
