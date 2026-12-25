package ml.kalanblowso.identityaccess.infrastructure.config.security;

import ml.kalanblowso.identityaccess.application.command.AuthenticateCmd;
import ml.kalanblowso.identityaccess.application.usecases.AuthenticateAccountUseCase;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

/**
 * Premier facteur : delegue a AuthenticateAccountUseCase (I2 : hash
 * DelegatingPasswordEncoder, erreurs identiques, verrouillage IA-10).
 * Le succes emet FACTOR_PASSWORD, et rien d'autre.
 */
public class AccountPasswordAuthenticationProvider implements AuthenticationProvider {

    private final AuthenticateAccountUseCase authenticateUseCase;

    public AccountPasswordAuthenticationProvider(AuthenticateAccountUseCase authenticateUseCase) {
        this.authenticateUseCase = authenticateUseCase;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String login = String.valueOf(authentication.getPrincipal());
        String password = authentication.getCredentials() == null
                ? "" : String.valueOf(authentication.getCredentials());
        AccountId accountId = authenticateUseCase.authenticate(
                new AuthenticateCmd(login, password, sourceKey()));
        return UsernamePasswordAuthenticationToken.authenticated(
                accountId, null,
                List.of(FactorGrantedAuthority.fromAuthority(FactorGrantedAuthority.PASSWORD_AUTHORITY)));
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

    private String sourceKey() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            String remoteAddr = attributes.getRequest().getRemoteAddr();
            if (remoteAddr != null && !remoteAddr.isBlank()) {
                return remoteAddr;
            }
        }
        return "interne";
    }
}
