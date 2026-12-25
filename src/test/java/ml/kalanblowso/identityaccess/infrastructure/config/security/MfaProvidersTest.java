package ml.kalanblowso.identityaccess.infrastructure.config.security;

import ml.kalanblowso.identityaccess.application.port.input.AuthenticateAccountInputPort;
import ml.kalanblowso.identityaccess.application.port.input.TotpInputPort;
import ml.kalanblowso.identityaccess.application.port.output.AccountCredentialRepository;
import ml.kalanblowso.identityaccess.application.port.output.AccountRepository;
import ml.kalanblowso.identityaccess.application.port.output.LoginSourceThrottleRepository;
import ml.kalanblowso.identityaccess.application.port.output.RoleAssignmentRepository;
import ml.kalanblowso.identityaccess.application.port.output.TotpCredentialRepository;
import ml.kalanblowso.identityaccess.application.port.output.TotpRecoveryCodeRepository;
import ml.kalanblowso.identityaccess.application.service.EnrolmentResult;
import ml.kalanblowso.identityaccess.application.service.MfaPolicy;
import ml.kalanblowso.identityaccess.application.service.TotpCodeGenerator;
import ml.kalanblowso.identityaccess.application.service.TotpSecretCipher;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountCredential;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.model.LoginSourceThrottle;
import ml.kalanblowso.identityaccess.domain.model.RoleAssignment;
import ml.kalanblowso.identityaccess.domain.model.TotpCredential;
import ml.kalanblowso.identityaccess.domain.model.TotpRecoveryCode;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.domain.vo.PersonRef;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MfaProvidersTest {

    static class FakeAccounts implements AccountRepository {
        final Map<AccountId, Account> byId = new HashMap<>();
        public Optional<Account> findById(AccountId id) { return Optional.ofNullable(byId.get(id)); }
        public Optional<Account> findByLogin(String login) {
            return byId.values().stream().filter(a -> a.login().equals(login)).findFirst();
        }
        public boolean existsByLogin(String login) { return findByLogin(login).isPresent(); }
        public List<Account> findByPersonRef(PersonRef r) { return List.of(); }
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
        public Optional<LoginSourceThrottle> findBySourceKey(String k) { return Optional.ofNullable(bySource.get(k)); }
        public void save(LoginSourceThrottle t) { bySource.put(t.sourceKey(), t); }
    }

    static class FakeTotpCredentials implements TotpCredentialRepository {
        final Map<AccountId, TotpCredential> byAccount = new HashMap<>();
        public Optional<TotpCredential> findByAccountId(AccountId id) { return Optional.ofNullable(byAccount.get(id)); }
        public void save(TotpCredential c) { byAccount.put(c.accountId(), c); }
        public void deleteByAccountId(AccountId id) { byAccount.remove(id); }
    }

    static class FakeRecovery implements TotpRecoveryCodeRepository {
        final List<TotpRecoveryCode> codes = new ArrayList<>();
        public List<TotpRecoveryCode> findByAccountId(AccountId id) {
            return codes.stream().filter(c -> c.accountId().equals(id)).toList();
        }
        public Optional<TotpRecoveryCode> findByAccountIdAndCodeHash(AccountId id, String h) {
            return codes.stream().filter(c -> c.accountId().equals(id) && c.codeHash().equals(h)).findFirst();
        }
        public void saveAll(List<TotpRecoveryCode> toSave) { codes.addAll(toSave); }
        public void save(TotpRecoveryCode code) {
            codes.removeIf(c -> c.accountId().equals(code.accountId()) && c.codeHash().equals(code.codeHash()));
            codes.add(code);
        }
        public void deleteByAccountId(AccountId id) { codes.removeIf(c -> c.accountId().equals(id)); }
    }

    static class FakeRoleAssignments implements RoleAssignmentRepository {
        final List<RoleAssignment> all = new ArrayList<>();
        public void save(RoleAssignment r) { all.add(r); }
        public List<RoleAssignment> findByAccountId(AccountId id) {
            return all.stream().filter(r -> r.accountId().equals(id)).toList();
        }
        public void deleteByAccountId(AccountId id) { all.removeIf(r -> r.accountId().equals(id)); }
    }

    private static final Instant NOW = Instant.ofEpochSecond(59);
    private static final byte[] TEST_KEY = new byte[32];

    static {
        for (int i = 0; i < TEST_KEY.length; i++) {
            TEST_KEY[i] = (byte) (i + 7);
        }
    }

    private record Fixture(FakeAccounts accounts, FakeCredentials credentials, PasswordEncoder encoder, AccountId accountId,
                           FakeTotpCredentials totpCredentials, TotpInputPort totpPort,
                           FakeRoleAssignments roleAssignments) {}

    private Fixture fixture() {
        FakeAccounts accounts = new FakeAccounts();
        FakeCredentials credentials = new FakeCredentials();
        FakeThrottles throttles = new FakeThrottles();
        PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        AccountId accountId = new AccountId(UUID.randomUUID());
        accounts.save(new Account(accountId, "directeur@example.ml", AccountStatus.ACTIVE, null));
        credentials.save(new AccountCredential(accountId, encoder.encode("BonMotDePasse1!"), 0, null, null, null));
        FakeTotpCredentials totpCredentials = new FakeTotpCredentials();
        TotpInputPort totpPort = new TotpInputPort(totpCredentials, new FakeRecovery(),
                new TotpSecretCipher(TEST_KEY), Clock.fixed(NOW, ZoneOffset.UTC));
        return new Fixture(accounts, credentials, encoder, accountId, totpCredentials, totpPort, new FakeRoleAssignments());
    }

    private AccountPasswordAuthenticationProvider passwordProvider(Fixture f) {
        var authenticate = new AuthenticateAccountInputPort(f.accounts(), f.credentials(),
                new FakeThrottles(), f.encoder(), Clock.fixed(NOW, ZoneOffset.UTC));
        return new AccountPasswordAuthenticationProvider(authenticate);
    }

    @Test
    void shouldGrantPasswordFactorOnly() {
        Fixture f = fixture();
        var provider = passwordProvider(f);

        Authentication auth = provider.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated("directeur@example.ml", "BonMotDePasse1!"));

        assertThat(auth.isAuthenticated()).isTrue();
        assertThat(auth.getPrincipal()).isEqualTo(f.accountId());
        assertThat(auth.getAuthorities()).extracting("authority")
                .contains(FactorGrantedAuthority.PASSWORD_AUTHORITY)
                .doesNotContain("FACTOR_TOTP");
    }

    @Test
    void shouldRejectWrongPassword() {
        Fixture f = fixture();
        var provider = passwordProvider(f);

        assertThatThrownBy(() -> provider.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated("directeur@example.ml", "mauvais")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void shouldGrantTotpFactorAfterPasswordAndRejectReplay() {
        Fixture f = fixture();
        EnrolmentResult enrolment = f.totpPort().enroll(f.accountId());
        byte[] secret = TotpCodeGenerator.decodeBase32(enrolment.secretBase32());
        f.totpPort().confirmEnrolment(f.accountId(), TotpCodeGenerator.codeAt(secret, 59));
        var provider = new TotpAuthenticationProvider(f.totpPort(), f.totpCredentials());

        Authentication auth = provider.authenticate(
                new TotpAuthenticationToken(f.accountId(), TotpCodeGenerator.codeAt(secret, 89)));

        assertThat(auth.isAuthenticated()).isTrue();
        assertThat(auth.getAuthorities()).extracting("authority").contains("FACTOR_TOTP");
        // Rejeu immediat refuse
        assertThatThrownBy(() -> provider.authenticate(
                new TotpAuthenticationToken(f.accountId(), TotpCodeGenerator.codeAt(secret, 89))))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void shouldSignalNotEnrolledRatherThanLetThrough() {
        Fixture f = fixture();
        var provider = new TotpAuthenticationProvider(f.totpPort(), f.totpCredentials());

        assertThatThrownBy(() -> provider.authenticate(
                new TotpAuthenticationToken(f.accountId(), "123456")))
                .isInstanceOf(TotpNotEnrolledException.class);
    }

    @Test
    void shouldRequireTotpForStaffRolesOnly() {
        Fixture f = fixture();
        f.roleAssignments().save(new RoleAssignment(f.accountId(), "DIRECTEUR", "ETABLISSEMENT", "ETAB-A",
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)));
        MfaPolicy policy = new MfaPolicy(f.roleAssignments(), f.totpCredentials(),
                Clock.fixed(Instant.parse("2026-06-01T08:00:00Z"), ZoneOffset.UTC));

        Authentication passwordOnly = UsernamePasswordAuthenticationToken.authenticated(
                f.accountId(), null,
                List.of(FactorGrantedAuthority.fromAuthority(FactorGrantedAuthority.PASSWORD_AUTHORITY)));

        assertThat(policy.isTotpRequired(f.accountId())).isTrue();
        assertThat(policy.isSatisfied(passwordOnly, f.accountId())).isFalse();

        Authentication withTotp = UsernamePasswordAuthenticationToken.authenticated(
                f.accountId(), null,
                List.of(FactorGrantedAuthority.fromAuthority(FactorGrantedAuthority.PASSWORD_AUTHORITY),
                        FactorGrantedAuthority.fromAuthority("FACTOR_TOTP")));
        assertThat(policy.isSatisfied(withTotp, f.accountId())).isTrue();
    }

    @Test
    void shouldNotRequireTotpForParentWithoutStaffRoleOrEnrolment() {
        Fixture f = fixture();
        MfaPolicy policy = new MfaPolicy(f.roleAssignments(), f.totpCredentials(),
                Clock.fixed(Instant.parse("2026-06-01T08:00:00Z"), ZoneOffset.UTC));

        Authentication passwordOnly = UsernamePasswordAuthenticationToken.authenticated(
                f.accountId(), null,
                List.of(FactorGrantedAuthority.fromAuthority(FactorGrantedAuthority.PASSWORD_AUTHORITY)));

        assertThat(policy.isTotpRequired(f.accountId())).isFalse();
        assertThat(policy.isSatisfied(passwordOnly, f.accountId())).isTrue();
    }
}
