package ml.kalanblowso.identityaccess.application.usecases;

import ml.kalanblowso.identityaccess.application.command.ActivateAccountCmd;
import ml.kalanblowso.identityaccess.application.port.input.AccountActivationInputPort;
import ml.kalanblowso.identityaccess.application.port.output.AccountCredentialRepository;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountCredential;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AccountActivationServiceTest {

    static class FakeAccountRepository implements AccountRepository {
        final Map<AccountId, Account> byId = new HashMap<>();
        public Optional<Account> findById(AccountId id) { return Optional.ofNullable(byId.get(id)); }
        public Optional<Account> findByLogin(String login) {
            return byId.values().stream().filter(a -> a.login().equals(login)).findFirst();
        }
        public boolean existsByLogin(String login) { return findByLogin(login).isPresent(); }
        public java.util.List<Account> findByPersonRef(ml.kalanblowso.identityaccess.domain.vo.PersonRef ref) {
            return byId.values().stream().filter(a -> ref.equals(a.personRef())).toList();
        }
        public void save(Account account) { byId.put(account.id(), account); }
    }

    static class FakeCredentialRepository implements AccountCredentialRepository {
        final Map<AccountId, AccountCredential> byAccount = new HashMap<>();
        public Optional<AccountCredential> findByAccountId(AccountId id) { return Optional.ofNullable(byAccount.get(id)); }
        public Optional<AccountCredential> findByInvitationTokenHash(String tokenHash) {
            return byAccount.values().stream()
                    .filter(c -> tokenHash.equals(c.invitationTokenHash())).findFirst();
        }
        public void save(AccountCredential credential) { byAccount.put(credential.accountId(), credential); }
    }

    private static final Instant NOW = Instant.parse("2026-09-01T08:00:00Z");

    @Test
    void shouldActivateWithSingleUseInvitationAndDelegatingEncodedPassword() {
        FakeAccountRepository accounts = new FakeAccountRepository();
        FakeCredentialRepository credentials = new FakeCredentialRepository();
        PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        AccountActivationInputPort service = new AccountActivationInputPort(
                accounts, credentials, encoder, Clock.fixed(NOW, ZoneOffset.UTC));
        AccountId accountId = new AccountId(UUID.randomUUID());
        accounts.save(new Account(accountId, "parent@example.ml", AccountStatus.INVITED, null));

        String token = service.issueInvitation(accountId);
        service.activate(new ActivateAccountCmd(token, "MotDePasse!2026"));

        AccountCredential credential = credentials.findByAccountId(accountId).orElseThrow();
        assertThat(credential.passwordHash()).startsWith("{bcrypt}");
        assertThat(encoder.matches("MotDePasse!2026", credential.passwordHash())).isTrue();
        assertThat(credential.invitationTokenHash()).isNull();
        assertThat(accounts.findById(accountId).orElseThrow().status()).isEqualTo(AccountStatus.ACTIVE);

        // Single-use : la meme invitation ne peut pas etre rejouee
        assertThatThrownBy(() -> service.activate(new ActivateAccountCmd(token, "Autre!2026")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("invitation");
    }

    @Test
    void shouldRejectExpiredInvitation() {
        FakeAccountRepository accounts = new FakeAccountRepository();
        FakeCredentialRepository credentials = new FakeCredentialRepository();
        PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        AccountId accountId = new AccountId(UUID.randomUUID());
        accounts.save(new Account(accountId, "parent@example.ml", AccountStatus.INVITED, null));
        AccountActivationInputPort issuer = new AccountActivationInputPort(
                accounts, credentials, encoder, Clock.fixed(NOW, ZoneOffset.UTC));
        String token = issuer.issueInvitation(accountId);

        AccountActivationInputPort afterExpiry = new AccountActivationInputPort(
                accounts, credentials, encoder,
                Clock.fixed(NOW.plusSeconds(73 * 3600), ZoneOffset.UTC));

        assertThatThrownBy(() -> afterExpiry.activate(new ActivateAccountCmd(token, "MotDePasse!2026")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("invitation");
        assertThat(accounts.findById(accountId).orElseThrow().status()).isEqualTo(AccountStatus.INVITED);
    }
}
