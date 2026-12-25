package ml.kalanblowso.identityaccess.domain.model;

import java.time.Instant;

/**
 * Compteur d'echecs d'authentification par source (IP), complementaire du
 * verrouillage par compte (IA-10) : empeche le balayage de comptes depuis
 * une meme source.
 */
public record LoginSourceThrottle(
        String sourceKey,
        int failedAttempts,
        Instant lockedUntil
) {
    public LoginSourceThrottle {
        sourceKey = ModelValidation.requiredText(sourceKey, "La source");
        if (failedAttempts < 0) {
            throw new IllegalArgumentException("Le compteur d'echecs est negatif");
        }
    }

    public boolean isLockedAt(Instant now) {
        return lockedUntil != null && now.isBefore(lockedUntil);
    }

    public LoginSourceThrottle recordFailure(Instant now) {
        int attempts = failedAttempts + 1;
        Instant newLockedUntil = attempts >= AccountCredential.MAX_FAILED_ATTEMPTS
                ? now.plus(AccountCredential.LOCK_DURATION) : lockedUntil;
        return new LoginSourceThrottle(sourceKey, attempts, newLockedUntil);
    }

    public LoginSourceThrottle resetFailures() {
        return new LoginSourceThrottle(sourceKey, 0, null);
    }
}
