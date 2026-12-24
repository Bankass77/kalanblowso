package ml.kalanblowso.identityaccess.infrastructure.config.security;

import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

/**
 * Jeton du facteur TOTP (second facteur, I4) : principal = AccountId,
 * credentials = le code saisi (effaces apres authentification reussie).
 */
public class TotpAuthenticationToken extends AbstractAuthenticationToken {

    private final AccountId accountId;
    private final String code;

    public TotpAuthenticationToken(AccountId accountId, String code) {
        super(java.util.List.of());
        this.accountId = accountId;
        this.code = code;
        setAuthenticated(false);
    }

    public TotpAuthenticationToken(AccountId accountId, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.accountId = accountId;
        this.code = null;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return code;
    }

    @Override
    public Object getPrincipal() {
        return accountId;
    }
}
