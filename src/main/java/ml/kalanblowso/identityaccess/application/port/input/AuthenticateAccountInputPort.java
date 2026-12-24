package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.application.command.AuthenticateCmd;
import ml.kalanblowso.identityaccess.application.port.output.AccountCredentialRepository;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.application.port.output.LoginSourceThrottleRepository;
import ml.kalanblowso.identityaccess.application.usecases.AuthenticateAccountUseCase;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.model.LoginSourceThrottle;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

/**
 * Authentification par login + mot de passe (usage interne : activation,
 * verification d'ecriture ; le login interactif passe par l'AS en I4/I5).
 * Erreurs strictement identiques pour compte inconnu et mot de passe faux.
 * Volontairement SANS @Transactional de classe : les compteurs d'echec
 * doivent etre persistes meme quand l'authentification echoue.
 */
@Service
public class AuthenticateAccountInputPort implements AuthenticateAccountUseCase {

    private static final Logger log = LoggerFactory.getLogger(AuthenticateAccountInputPort.class);
    static final String GENERIC_FAILURE = "Identifiants invalides";

    private final AccountRepository accountRepository;
    private final AccountCredentialRepository credentialRepository;
    private final LoginSourceThrottleRepository throttleRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final String dummyHash;

    public AuthenticateAccountInputPort(AccountRepository accountRepository,
                                        AccountCredentialRepository credentialRepository,
                                        LoginSourceThrottleRepository throttleRepository,
                                        PasswordEncoder passwordEncoder,
                                        Clock clock) {
        this.accountRepository = accountRepository;
        this.credentialRepository = credentialRepository;
        this.throttleRepository = throttleRepository;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.dummyHash = passwordEncoder.encode("compte-inexistant");
    }

    @Override
    public AccountId authenticate(AuthenticateCmd cmd) {
        Instant now = clock.instant();
        Optional<LoginSourceThrottle> source = throttleRepository.findBySourceKey(cmd.sourceKey());
        if (source.filter(t -> t.isLockedAt(now)).isPresent()) {
            throw badCredentials();
        }

        Optional<Account> account = accountRepository.findByLogin(cmd.login())
                .filter(a -> a.status() == AccountStatus.ACTIVE);
        if (account.isEmpty()) {
            // Comparaison factice pour ne pas reveler l'existence du compte par le timing
            passwordEncoder.matches(cmd.password(), dummyHash);
            registerSourceFailure(cmd.sourceKey(), now);
            throw badCredentials();
        }

        var credential = credentialRepository.findByAccountId(account.get().id()).orElse(null);
        if (credential == null) {
            registerSourceFailure(cmd.sourceKey(), now);
            throw badCredentials();
        }
        if (credential.isLockedAt(now)) {
            throw badCredentials();
        }

        boolean matches = credential.passwordHash() != null
                && passwordEncoder.matches(cmd.password(), credential.passwordHash());
        if (!matches) {
            credentialRepository.save(credential.recordFailure(now));
            registerSourceFailure(cmd.sourceKey(), now);
            log.info("Echec d'authentification compte={} source={}", account.get().id(), cmd.sourceKey());
            throw badCredentials();
        }

        if (credential.failedAttempts() > 0 || credential.lockedUntil() != null) {
            credentialRepository.save(credential.resetFailures());
        }
        source.ifPresent(t -> {
            if (t.failedAttempts() > 0 || t.lockedUntil() != null) {
                throttleRepository.save(t.resetFailures());
            }
        });
        log.info("Authentification reussie compte={}", account.get().id());
        return account.get().id();
    }

    private void registerSourceFailure(String sourceKey, Instant now) {
        LoginSourceThrottle throttle = throttleRepository.findBySourceKey(sourceKey)
                .orElseGet(() -> new LoginSourceThrottle(sourceKey, 0, null));
        throttleRepository.save(throttle.recordFailure(now));
    }

    private BadCredentialsException badCredentials() {
        return new BadCredentialsException(GENERIC_FAILURE);
    }
}
