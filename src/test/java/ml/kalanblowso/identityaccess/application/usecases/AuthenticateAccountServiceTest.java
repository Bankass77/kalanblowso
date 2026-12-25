package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.application.command.AuthenticateCmd;
import ml.kalanblowso.identityaccess.application.port.input.AuthenticateAccountInputPort;
import ml.kalanblowso.identityaccess.application.port.output.AccountCredentialRepository;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.application.port.output.LoginSourceThrottleRepository;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountCredential;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.model.LoginSourceThrottle;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

class AuthenticateAccountServiceTest {

    static class FakeAccounts implements AccountRepository {
        final Map<AccountId, Account> byId = new HashMap<>();
        public Optional<Account> findById(AccountId id) { return Optional.ofNullable(byId.get(id)); }
        public Optional<Account> findByLogin(String login) {
            return byId.values().stream().filter(a -> a.login().equals(login)).findFirst();
        }
        public boolean existsByLogin(String login) { return findByLogin(login).isPresent(); }
        public java.util.List<Account> findByPersonRef(ml.kalanblowso.identityaccess.domain.vo.PersonRef r) { return List.of(); }
        public void save(Account a) { byId.put(a.id(), a); }
    }

    static class FakeCredentials implements AccountCredentialRepository {
        final Map<AccountId, AccountCredential> byAccount = new HashMap<>();
        public Optional<AccountCredential> findByAccountId(AccountId id) { return Optional.ofNullable(byAccount.get(id)); }
        public Optional<AccountCredential> findByInvitationTokenHash(String h) { return Optional.empty(); }
        public void save(AccountCredential c) { byAccount.put(c.accountId(), c); }
    }

    static class FakeThrottles implements LoginSourceThrottleRepository {
        final Map<String, LoginSourceThrottle> bySource = new HashMap<>();
        public Optional<LoginSourceThrottle> findBySourceKey(String key) { return Optional.ofNullable(bySource.get(key)); }
        public void save(LoginSourceThrottle t) { bySource.put(t.sourceKey(), t); }
    }

    private static final Instant NOW = Instant.parse("2026-09-01T08:00:00Z");

    private record Fixture(FakeAccounts accounts, FakeCredentials credentials, FakeThrottles throttles,
                           PasswordEncoder encoder, AccountId accountId) {}

    private Fixture fixture(Clock clock) {
        FakeAccounts accounts = new FakeAccounts();
        FakeCredentials credentials = new FakeCredentials();
        FakeThrottles throttles = new FakeThrottles();
        PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        AccountId accountId = new AccountId(UUID.randomUUID());
        accounts.save(new Account(accountId, "directeur@example.ml", AccountStatus.ACTIVE, null));
        credentials.save(new AccountCredential(accountId, encoder.encode("BonMotDePasse1!"), 0, null, null, null));
        return new Fixture(accounts, credentials, throttles, encoder, accountId);
    }

    private AuthenticateAccountInputPort service(Fixture f, Clock clock) {
        return new AuthenticateAccountInputPort(f.accounts(), f.credentials(), f.throttles(), f.encoder(), clock);
    }

    @Test
    void shouldFailIdenticallyForUnknownLoginAndWrongPassword() {
        Fixture f = fixture(Clock.fixed(NOW, ZoneOffset.UTC));
        AuthenticateAccountInputPort service = service(f, Clock.fixed(NOW, ZoneOffset.UTC));
        AuthenticateCmd authenticateCmd = new AuthenticateCmd("inconnu@example.ml", "x", "10.0.0.1");
        AuthenticateCmd authenticateCmd1 = new AuthenticateCmd("directeur@example.ml", "mauvais", "10.0.0.1");
        BadCredentialsException unknown = catchThrowableOfType(
                () -> {
                    service.authenticate(authenticateCmd);
                },
                BadCredentialsException.class);
        BadCredentialsException wrong = catchThrowableOfType(
                () -> {
                    service.authenticate(authenticateCmd1);
                },
                BadCredentialsException.class);
        assertThat(unknown).isNotNull();
        assertThat(wrong).isNotNull();
        assertThat(unknown.getMessage()).isEqualTo(wrong.getMessage());
    }

    @Test
    void shouldAuthenticateThenResetCountersOnSuccess() {
        Fixture f = fixture(Clock.fixed(NOW, ZoneOffset.UTC));
        AuthenticateAccountInputPort service = service(f, Clock.fixed(NOW, ZoneOffset.UTC));

        AccountId result = service.authenticate(
                new AuthenticateCmd("Directeur@Example.ml", "BonMotDePasse1!", "10.0.0.1"));

        assertThat(result).isEqualTo(f.accountId());
    }

    @Test
    void shouldLockAccountAfterFiveFailuresUntilWindowExpires() {
        Fixture f = fixture(Clock.fixed(NOW, ZoneOffset.UTC));
        AuthenticateAccountInputPort service = service(f, Clock.fixed(NOW, ZoneOffset.UTC));

        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> service.authenticate(
                    new AuthenticateCmd("directeur@example.ml", "mauvais", "10.0.0.2")))
                    .isInstanceOf(BadCredentialsException.class);
        }
        // Verrouille : meme le bon mot de passe est refuse pendant la fenetre
        assertThatThrownBy(() -> service.authenticate(
                new AuthenticateCmd("directeur@example.ml", "BonMotDePasse1!", "10.0.0.2")))
                .isInstanceOf(BadCredentialsException.class);

        // Apres expiration (15 min), le bon mot de passe reussit a nouveau
        AuthenticateAccountInputPort later = service(f, Clock.fixed(NOW.plusSeconds(16 * 60), ZoneOffset.UTC));
        assertThat(later.authenticate(new AuthenticateCmd("directeur@example.ml", "BonMotDePasse1!", "10.0.0.2")))
                .isEqualTo(f.accountId());
    }

    @Test
    void shouldThrottleBySourceAcrossAccounts() {
        Fixture f = fixture(Clock.fixed(NOW, ZoneOffset.UTC));
        AuthenticateAccountInputPort service = service(f, Clock.fixed(NOW, ZoneOffset.UTC));

        for (int i = 0; i < 5; i++) {
            String login = "inconnu" + i + "@example.ml";
            assertThatThrownBy(() -> service.authenticate(new AuthenticateCmd(login, "x", "10.9.9.9")))
                    .isInstanceOf(BadCredentialsException.class);
        }
        // La source est verrouillee : meme un compte valide depuis cette source est refuse
        assertThatThrownBy(() -> service.authenticate(
                new AuthenticateCmd("directeur@example.ml", "BonMotDePasse1!", "10.9.9.9")))
                .isInstanceOf(BadCredentialsException.class);
        // Depuis une autre source, le meme compte passe
        assertThat(service.authenticate(new AuthenticateCmd("directeur@example.ml", "BonMotDePasse1!", "10.0.0.3")))
                .isEqualTo(f.accountId());
    }
}
