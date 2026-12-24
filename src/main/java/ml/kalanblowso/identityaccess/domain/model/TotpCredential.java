package ml.kalanblowso.identityaccess.domain.model;

import ml.kalanblowso.identityaccess.domain.vo.AccountId;

import java.time.Instant;
import java.util.Objects;

/**
 * Facteur TOTP d'un compte. encryptedSecret contient le secret chiffre
 * (AES-GCM, cle hors base). Le facteur n'est actif qu'apres la premiere
 * verification reussie a l'enrolement ; lastAcceptedStep empeche le rejeu.
 */
public record TotpCredential(
        AccountId accountId,
        String encryptedSecret,
        boolean active,
        long lastAcceptedStep,
        int failedAttempts,
        Instant lockedUntil
) {
    public TotpCredential {
        ModelValidation.requiredId(accountId, "L'identifiant compte");
        Objects.requireNonNull(encryptedSecret, "Le secret chiffre est obligatoire");
        if (failedAttempts < 0) {
            throw new IllegalArgumentException("Le compteur d'echecs est negatif");
        }
    }

    public static TotpCredential pending(AccountId accountId, String encryptedSecret) {
        return new TotpCredential(accountId, encryptedSecret, false, -1, 0, null);
    }

    public boolean isLockedAt(Instant now) {
        return lockedUntil != null && now.isBefore(lockedUntil);
    }

    public TotpCredential activate(long acceptedStep) {
        return new TotpCredential(accountId, encryptedSecret, true, acceptedStep, 0, null);
    }

    public TotpCredential acceptStep(long acceptedStep) {
        return new TotpCredential(accountId, encryptedSecret, active, acceptedStep, 0, null);
    }

    public TotpCredential recordFailure(Instant now) {
        int attempts = failedAttempts + 1;
        Instant newLockedUntil = attempts >= AccountCredential.MAX_FAILED_ATTEMPTS
                ? now.plus(AccountCredential.LOCK_DURATION) : lockedUntil;
        return new TotpCredential(accountId, encryptedSecret, active, lastAcceptedStep, attempts, newLockedUntil);
    }
}
