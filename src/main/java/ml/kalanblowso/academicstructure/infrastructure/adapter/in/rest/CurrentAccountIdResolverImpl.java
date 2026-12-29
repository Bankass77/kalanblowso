package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.api.CurrentAccountIdResolver;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Implémentation de {@link CurrentAccountIdResolver} qui extrait l'identifiant du compte
 * courant depuis le principal du contexte de sécurité Spring.
 *
 * <p>L'ordre de résolution est :</p>
 * <ol>
 *   <li>si le principal est un {@link UserDetails}, son {@code username} est parsé en UUID ;</li>
 *   <li>sinon, on invoque par réflexion la méthode {@code getId()} du principal et on attend un UUID ;</li>
 *   <li>en dernier recours, le {@code toString()} du principal est parsé en UUID.</li>
 * </ol>
 *
 * <p>Tout échec de résolution lève un {@link AccessDeniedException}.</p>
 */
@Component
public class CurrentAccountIdResolverImpl implements CurrentAccountIdResolver {

    @Override
    public UUID currentAccountId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new AccessDeniedException("Non authentifié");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof UserDetails ud) {
            try {
                return UUID.fromString(ud.getUsername());
            } catch (Exception e) {
                throw new AccessDeniedException("Sujet invalide");
            }
        }
        try {
            java.lang.reflect.Method m = principal.getClass().getMethod("getId");
            Object id = m.invoke(principal);
            if (id instanceof UUID uuid) {
                return uuid;
            }
        } catch (Exception ignored) {
        }
        String raw = principal.toString();
        try {
            return UUID.fromString(raw);
        } catch (Exception e) {
            throw new AccessDeniedException("Sujet invalide");
        }
    }
}
