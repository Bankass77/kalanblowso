package ml.kalanblowso.identityaccess.domain.model;

import ml.kalanblowso.identityaccess.domain.vo.AccountId;

import java.time.Instant;
import java.util.Objects;

/**
 * Code de secours TOTP : seul le hash SHA-256 est persiste, usage unique.
 */
public record TotpRecoveryCode(
        AccountId accountId,
        String codeHash,
        Instant usedAt
) {
    public TotpRecoveryCode {
        ModelValidation.requiredId(accountId, "L'identifiant compte");
        codeHash = ModelValidation.requiredText(codeHash, "Le hash du code");
    }

    public boolean isUsed() {
        return usedAt != null;
    }

    public TotpRecoveryCode markUsed(Instant now) {
        Objects.requireNonNull(now, "L'instant est obligatoire");
        return new TotpRecoveryCode(accountId, codeHash, now);
    }
}
