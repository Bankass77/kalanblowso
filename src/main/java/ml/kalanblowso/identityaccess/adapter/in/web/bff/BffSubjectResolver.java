package ml.kalanblowso.identityaccess.adapter.in.web.bff;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Resout le sujet courant depuis la session BFF puis le SecurityContext.
 */
public final class BffSubjectResolver {

    static final String SESSION_SUB_KEY = "bff.sub";

    private BffSubjectResolver() {
    }

    public static Optional<String> resolve(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object sub = session.getAttribute(SESSION_SUB_KEY);
            if (sub instanceof String s && !s.isBlank()) {
                return Optional.of(s);
            }
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String name = authentication.getName();
            if (name != null && !name.isBlank() && !"anonymousUser".equals(name)) {
                return Optional.of(name);
            }
        }
        return Optional.empty();
    }
}
