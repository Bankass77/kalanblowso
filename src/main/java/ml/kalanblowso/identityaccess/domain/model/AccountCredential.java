package ml.kalanblowso.identityaccess.domain.model;

import ml.kalanblowso.identityaccess.domain.vo.AccountId;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Secret d'un compte : hash du mot de passe (DelegatingPasswordEncoder),
 * invitation en attente (hash du token, jamais le token lui-meme) et
 * compteurs de verrouillage (IA-10 : 5 echecs -> 15 min).
 */
public record AccountCredential(
        AccountId accountId,
        String passwordHash,
        int failedAttempts,
        Instant lockedUntil,
        String invitationTokenHash,
        Instant invitationExpiresAt
) {
    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    public AccountCredential {
        ModelValidation.requiredId(accountId, "L'identifiant compte");
        if (failedAttempts < 0) {
            throw new IllegalArgumentException("Le compteur d'echecs est negatif");
        }
    }

    public static AccountCredential invited(AccountId accountId, String invitationTokenHash, Instant invitationExpiresAt) {
        return new AccountCredential(accountId, null, 0, null, invitationTokenHash, invitationExpiresAt);
    }

    public boolean isLockedAt(Instant now) {
        return lockedUntil != null && now.isBefore(lockedUntil);
    }

    public AccountCredential recordFailure(Instant now) {
        int attempts = failedAttempts + 1;
        Instant newLockedUntil = attempts >= MAX_FAILED_ATTEMPTS ? now.plus(LOCK_DURATION) : lockedUntil;
        return new AccountCredential(accountId, passwordHash, attempts, newLockedUntil,
                invitationTokenHash, invitationExpiresAt);
    }

    public AccountCredential resetFailures() {
        return new AccountCredential(accountId, passwordHash, 0, null,
                invitationTokenHash, invitationExpiresAt);
    }

    public AccountCredential withPasswordHash(String newPasswordHash) {
        Objects.requireNonNull(newPasswordHash, "Le hash du mot de passe est obligatoire");
        return new AccountCredential(accountId, newPasswordHash, 0, null, null, null);
    }

    public AccountCredential withInvitation(String tokenHash, Instant expiresAt) {
        return new AccountCredential(accountId, passwordHash, failedAttempts, lockedUntil, tokenHash, expiresAt);
    }
}
