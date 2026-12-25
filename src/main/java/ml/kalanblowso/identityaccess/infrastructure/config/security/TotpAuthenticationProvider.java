package ml.kalanblowso.identityaccess.infrastructure.config.security;

import ml.kalanblowso.identityaccess.application.port.output.TotpCredentialRepository;
import ml.kalanblowso.identityaccess.application.usecases.VerifyTotpUseCase;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.FactorGrantedAuthority;

import java.util.List;

/**
 * Second facteur TOTP (I4) : delegue la verification a VerifyTotpUseCase (I3,
 * anti-rejeu + verrouillage). Succes -> FACTOR_TOTP. Facteur absent ou
 * enrolement non confirme -> TotpNotEnrolledException (envoi a l'enrolement).
 */
public class TotpAuthenticationProvider implements AuthenticationProvider {

    public static final String FACTOR_TOTP = "FACTOR_TOTP";

    private final VerifyTotpUseCase verifyTotpUseCase;
    private final TotpCredentialRepository credentialRepository;

    public TotpAuthenticationProvider(VerifyTotpUseCase verifyTotpUseCase,
                                      TotpCredentialRepository credentialRepository) {
        this.verifyTotpUseCase = verifyTotpUseCase;
        this.credentialRepository = credentialRepository;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        AccountId accountId = (AccountId) authentication.getPrincipal();
        String code = authentication.getCredentials() == null
                ? "" : String.valueOf(authentication.getCredentials());
        boolean enrolled = credentialRepository.findByAccountId(accountId)
                .map(c -> c.active())
                .orElse(false);
        if (!enrolled) {
            throw new TotpNotEnrolledException("facteur TOTP non enrole pour ce compte");
        }
        try {
            verifyTotpUseCase.verify(accountId, code);
        } catch (IllegalArgumentException e) {
            throw new BadCredentialsException("code TOTP invalide");
        }
        return new TotpAuthenticationToken(accountId,
                List.of(FactorGrantedAuthority.fromAuthority(FACTOR_TOTP)));
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return TotpAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
