package ml.kalanblowso.identityaccess.domain.model;

import ml.kalanblowso.identityaccess.domain.vo.AccountId;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Attribution d'un role a un compte, limitee a un perimetre
 * (plateforme, autorite, groupe ou etablissement) et a une fenetre de dates.
 * Hors fenetre ou hors perimetre, le compte n'a aucun droit (D-S1/D-S2).
 */
public record RoleAssignment(
        AccountId accountId,
        String role,
        String scopeType,
        String scopeId,
        LocalDate validFrom,
        LocalDate validTo
) {
    public RoleAssignment {
        ModelValidation.requiredId(accountId, "L'identifiant compte");
        role = ModelValidation.requiredText(role, "Le role");
        scopeType = ModelValidation.requiredText(scopeType, "Le type de perimetre");
        scopeId = ModelValidation.requiredText(scopeId, "L'identifiant de perimetre");
        Objects.requireNonNull(validFrom, "La date de debut est obligatoire");
        if (validTo != null && validTo.isBefore(validFrom)) {
            throw new IllegalArgumentException("La date de fin precede la date de debut");
        }
    }

    public boolean covers(String scopeType, String scopeId, LocalDate on) {
        return this.scopeType.equals(scopeType)
                && this.scopeId.equals(scopeId)
                && !on.isBefore(validFrom)
                && (validTo == null || !on.isAfter(validTo));
    }
}
