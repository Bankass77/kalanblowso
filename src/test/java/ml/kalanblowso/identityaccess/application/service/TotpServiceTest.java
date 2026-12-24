package ml.kalanblowso.identityaccess.application.service;

import ml.kalanblowso.identityaccess.application.port.input.TotpInputPort;
import ml.kalanblowso.identityaccess.application.port.output.TotpCredentialRepository;
import ml.kalanblowso.identityaccess.application.port.output.TotpRecoveryCodeRepository;
import ml.kalanblowso.identityaccess.domain.model.TotpCredential;
import ml.kalanblowso.identityaccess.domain.model.TotpRecoveryCode;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TotpServiceTest {

    static class FakeCredentials implements TotpCredentialRepository {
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
        public Optional<TotpRecoveryCode> findByAccountIdAndCodeHash(AccountId id, String hash) {
            return codes.stream().filter(c -> c.accountId().equals(id) && c.codeHash().equals(hash)).findFirst();
        }
        public void saveAll(List<TotpRecoveryCode> toSave) { codes.addAll(toSave); }
        public void save(TotpRecoveryCode code) {
            codes.removeIf(c -> c.accountId().equals(code.accountId()) && c.codeHash().equals(code.codeHash()));
            codes.add(code);
        }
        public void deleteByAccountId(AccountId id) { codes.removeIf(c -> c.accountId().equals(id)); }
    }

    private static final byte[] TEST_KEY = new byte[32];

    static {
        for (int i = 0; i < TEST_KEY.length; i++) {
            TEST_KEY[i] = (byte) (i + 1);
        }
    }

    private record Fixture(FakeCredentials credentials, FakeRecovery recovery, TotpInputPort service, AccountId accountId) {}

    private Fixture fixture(Clock clock) {
        FakeCredentials credentials = new FakeCredentials();
        FakeRecovery recovery = new FakeRecovery();
        TotpSecretCipher cipher = new TotpSecretCipher(TEST_KEY);
        TotpInputPort service = new TotpInputPort(credentials, recovery, cipher, clock);
        return new Fixture(credentials, recovery, service, new AccountId(UUID.randomUUID()));
    }

    @Test
    void shouldConformToRfc6238Vectors() {
        // RFC 6238 SHA-1 : secret ASCII "12345678901234567890" (base32 GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ)
        // T=59s -> compteur 1 -> code 8 chiffres 94287082, tronque 6 chiffres : 287082
        byte[] secret = "12345678901234567890".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(TotpCodeGenerator.codeAt(secret, 59)).isEqualTo("287082");
        // T=1111111109s -> compteur 37037036 -> 07081804 -> 081804
        assertThat(TotpCodeGenerator.codeAt(secret, 1111111109L)).isEqualTo("081804");
    }

    @Test
    void shouldActivateFactorOnlyAfterFirstValidCode() {
        Fixture f = fixture(Clock.fixed(Instant.ofEpochSecond(59), ZoneOffset.UTC));

        EnrolmentResult enrolment = f.service().enroll(f.accountId());
        assertThat(enrolment.secretBase32()).isNotBlank();
        assertThat(enrolment.otpauthUri()).contains("otpauth://totp/");
        assertThat(enrolment.recoveryCodes()).isNotEmpty();

        // Pas encore actif : une verification ordinaire est refusee
        String code = TotpCodeGenerator.codeAt(
                decodeBase32(enrolment.secretBase32()), 59);
        assertThatThrownBy(() -> f.service().verify(f.accountId(), code))
                .isInstanceOf(IllegalArgumentException.class);

        f.service().confirmEnrolment(f.accountId(), code);

        assertThat(f.service().verify(f.accountId(),
                TotpCodeGenerator.codeAt(decodeBase32(enrolment.secretBase32()), 89))).isTrue();
    }

    @Test
    void shouldEncryptSecretAtRest() {
        Fixture f = fixture(Clock.fixed(Instant.ofEpochSecond(59), ZoneOffset.UTC));
        EnrolmentResult enrolment = f.service().enroll(f.accountId());

        String stored = f.credentials().findByAccountId(f.accountId()).orElseThrow().encryptedSecret();
        assertThat(stored).isNotNull();
        assertThat(stored).doesNotContain(enrolment.secretBase32());
        assertThat(stored).doesNotContain("GEZD");
    }

    @Test
    void shouldRejectReplayedCode() {
        Fixture f = fixture(Clock.fixed(Instant.ofEpochSecond(59), ZoneOffset.UTC));
        EnrolmentResult enrolment = f.service().enroll(f.accountId());
        String code = TotpCodeGenerator.codeAt(decodeBase32(enrolment.secretBase32()), 59);
        f.service().confirmEnrolment(f.accountId(), code);

        // Meme code, meme fenetre : rejeu refuse (pas de temps deja accepte)
        assertThatThrownBy(() -> f.service().verify(f.accountId(), code))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldAcceptOneStepToleranceButRejectBeyond() {
        Instant t0 = Instant.ofEpochSecond(59);
        Fixture f = fixture(Clock.fixed(t0, ZoneOffset.UTC));
        EnrolmentResult enrolment = f.service().enroll(f.accountId());
        byte[] secret = decodeBase32(enrolment.secretBase32());
        f.service().confirmEnrolment(f.accountId(), TotpCodeGenerator.codeAt(secret, 59));

        // A T+30s, le code de T (fenetre precedente, -1 pas) reste accepte s'il n'a pas ete utilise
        TotpInputPort atT30 = serviceAt(f, t0.plusSeconds(30));
        assertThat(atT30.verify(f.accountId(), TotpCodeGenerator.codeAt(secret, 89))).isTrue();

        // Le code de T+60 (anticipe de deux pas depuis T) est refuse a T
        assertThatThrownBy(() -> f.service().verify(f.accountId(), TotpCodeGenerator.codeAt(secret, 119)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldUseRecoveryCodeOnceOnly() {
        Fixture f = fixture(Clock.fixed(Instant.ofEpochSecond(59), ZoneOffset.UTC));
        EnrolmentResult enrolment = f.service().enroll(f.accountId());
        byte[] secret = decodeBase32(enrolment.secretBase32());
        f.service().confirmEnrolment(f.accountId(), TotpCodeGenerator.codeAt(secret, 59));

        String recoveryCode = enrolment.recoveryCodes().get(0);
        assertThat(f.service().verifyRecoveryCode(f.accountId(), recoveryCode)).isTrue();
        assertThatThrownBy(() -> f.service().verifyRecoveryCode(f.accountId(), recoveryCode))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrottleAfterFiveWrongCodes() {
        Fixture f = fixture(Clock.fixed(Instant.ofEpochSecond(59), ZoneOffset.UTC));
        EnrolmentResult enrolment = f.service().enroll(f.accountId());
        byte[] secret = decodeBase32(enrolment.secretBase32());
        f.service().confirmEnrolment(f.accountId(), TotpCodeGenerator.codeAt(secret, 59));

        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> f.service().verify(f.accountId(), "000000"))
                    .isInstanceOf(IllegalArgumentException.class);
        }
        // Verrouille 15 min : meme le code courant est refuse
        assertThatThrownBy(() -> f.service().verify(f.accountId(), TotpCodeGenerator.codeAt(secret, 89)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldAdminResetClearTotpState() {
        Fixture f = fixture(Clock.fixed(Instant.ofEpochSecond(59), ZoneOffset.UTC));
        EnrolmentResult enrolment = f.service().enroll(f.accountId());
        byte[] secret = decodeBase32(enrolment.secretBase32());
        f.service().confirmEnrolment(f.accountId(), TotpCodeGenerator.codeAt(secret, 59));

        f.service().adminReset(f.accountId(), new AccountId(UUID.randomUUID()));

        assertThat(f.credentials().findByAccountId(f.accountId())).isEmpty();
        assertThat(f.recovery().findByAccountId(f.accountId())).isEmpty();
        assertThatThrownBy(() -> f.service().verify(f.accountId(), TotpCodeGenerator.codeAt(secret, 89)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private TotpInputPort serviceAt(Fixture f, Instant instant) {
        return new TotpInputPort(f.credentials(), f.recovery(), new TotpSecretCipher(TEST_KEY),
                Clock.fixed(instant, ZoneOffset.UTC));
    }

    private static byte[] decodeBase32(String base32) {
        return TotpCodeGenerator.decodeBase32(base32);
    }
}
