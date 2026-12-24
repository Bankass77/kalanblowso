package ml.kalanblowso.identityaccess.application.port.input;

import ml.kalanblowso.identityaccess.application.port.output.TotpCredentialRepository;
import ml.kalanblowso.identityaccess.application.port.output.TotpRecoveryCodeRepository;
import ml.kalanblowso.identityaccess.application.service.EnrolmentResult;
import ml.kalanblowso.identityaccess.application.service.TotpCodeGenerator;
import ml.kalanblowso.identityaccess.application.service.TotpSecretCipher;
import ml.kalanblowso.identityaccess.application.usecases.EnrollTotpUseCase;
import ml.kalanblowso.identityaccess.application.usecases.VerifyTotpUseCase;
import ml.kalanblowso.identityaccess.domain.model.TotpCredential;
import ml.kalanblowso.identityaccess.domain.model.TotpRecoveryCode;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalLong;

/**
 * Enrolement, verification et reset TOTP (I3).
 * Volontairement sans @Transactional de classe : les compteurs d'echec
 * doivent persister meme quand la verification echoue.
 * Le secret n'est jamais logge ; les codes de secours jamais persistes en clair.
 */
@Service
public class TotpInputPort implements EnrollTotpUseCase, VerifyTotpUseCase {

    private static final Logger log = LoggerFactory.getLogger(TotpInputPort.class);
    private static final String INVALID_CODE = "code TOTP invalide";
    private static final String RECOVERY_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int RECOVERY_CODE_COUNT = 10;

    private final TotpCredentialRepository credentialRepository;
    private final TotpRecoveryCodeRepository recoveryCodeRepository;
    private final TotpSecretCipher cipher;
    private final Clock clock;

    public TotpInputPort(TotpCredentialRepository credentialRepository,
                         TotpRecoveryCodeRepository recoveryCodeRepository,
                         TotpSecretCipher cipher,
                         Clock clock) {
        this.credentialRepository = credentialRepository;
        this.recoveryCodeRepository = recoveryCodeRepository;
        this.cipher = cipher;
        this.clock = clock;
    }

    @Override
    public EnrolmentResult enroll(AccountId accountId) {
        byte[] secret = new byte[20];
        new SecureRandom().nextBytes(secret);
        credentialRepository.save(TotpCredential.pending(accountId, cipher.encrypt(secret)));

        List<String> plainCodes = new ArrayList<>();
        List<TotpRecoveryCode> hashed = new ArrayList<>();
        for (int i = 0; i < RECOVERY_CODE_COUNT; i++) {
            String plain = generateRecoveryCode();
            plainCodes.add(plain);
            hashed.add(new TotpRecoveryCode(accountId, hash(normalizeRecoveryCode(plain)), null));
        }
        recoveryCodeRepository.saveAll(hashed);

        String base32 = TotpCodeGenerator.encodeBase32(secret);
        String otpauthUri = "otpauth://totp/Kalanblowso:" + accountId
                + "?secret=" + base32 + "&issuer=Kalanblowso&algorithm=SHA1&digits=6&period=30";
        log.info("Enrolement TOTP initie compte={}", accountId);
        return new EnrolmentResult(base32, otpauthUri, plainCodes);
    }

    @Override
    public void confirmEnrolment(AccountId accountId, String code) {
        TotpCredential credential = requireCredential(accountId);
        byte[] secret = cipher.decrypt(credential.encryptedSecret());
        OptionalLong step = TotpCodeGenerator.matchingStep(secret, code, clock.instant());
        if (step.isEmpty()) {
            credentialRepository.save(credential.recordFailure(clock.instant()));
            throw new IllegalArgumentException(INVALID_CODE);
        }
        credentialRepository.save(credential.activate(step.getAsLong()));
        log.info("Facteur TOTP active compte={}", accountId);
    }

    @Override
    public boolean verify(AccountId accountId, String code) {
        TotpCredential credential = requireCredential(accountId);
        if (!credential.active()) {
            throw new IllegalArgumentException("facteur TOTP non actif");
        }
        Instant now = clock.instant();
        if (credential.isLockedAt(now)) {
            throw new IllegalArgumentException(INVALID_CODE);
        }
        byte[] secret = cipher.decrypt(credential.encryptedSecret());
        OptionalLong step = TotpCodeGenerator.matchingStep(secret, code, now);
        if (step.isEmpty() || step.getAsLong() <= credential.lastAcceptedStep()) {
            credentialRepository.save(credential.recordFailure(now));
            throw new IllegalArgumentException(INVALID_CODE);
        }
        credentialRepository.save(credential.acceptStep(step.getAsLong()));
        return true;
    }

    @Override
    public boolean verifyRecoveryCode(AccountId accountId, String recoveryCode) {
        TotpCredential credential = requireCredential(accountId);
        Instant now = clock.instant();
        if (credential.isLockedAt(now)) {
            throw new IllegalArgumentException(INVALID_CODE);
        }
        String normalized = normalizeRecoveryCode(recoveryCode == null ? "" : recoveryCode);
        Optional<TotpRecoveryCode> found = recoveryCodeRepository
                .findByAccountIdAndCodeHash(accountId, hash(normalized))
                .filter(c -> !c.isUsed());
        if (found.isEmpty()) {
            credentialRepository.save(credential.recordFailure(now));
            throw new IllegalArgumentException(INVALID_CODE);
        }
        recoveryCodeRepository.save(found.get().markUsed(now));
        credentialRepository.save(credential.acceptStep(credential.lastAcceptedStep()));
        return true;
    }

    @Override
    public void adminReset(AccountId accountId, AccountId administratorId) {
        credentialRepository.deleteByAccountId(accountId);
        recoveryCodeRepository.deleteByAccountId(accountId);
        log.info("Reset TOTP admin compte={} par admin={}", accountId, administratorId);
    }

    private TotpCredential requireCredential(AccountId accountId) {
        return credentialRepository.findByAccountId(accountId)
                .orElseThrow(() -> new IllegalArgumentException("facteur TOTP introuvable"));
    }

    private String generateRecoveryCode() {
        SecureRandom random = new SecureRandom();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            if (i == 4) {
                code.append('-');
            }
            code.append(RECOVERY_ALPHABET.charAt(random.nextInt(RECOVERY_ALPHABET.length())));
        }
        return code.toString();
    }

    private String normalizeRecoveryCode(String code) {
        return code.replace("-", "").trim().toUpperCase(Locale.ROOT);
    }

    private String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
