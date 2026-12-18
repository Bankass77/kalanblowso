package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

import java.util.Objects;

/**
 * Métadonnées d'une version bitemporelle.
 * actorId est l'identifiant UUID fourni par le module d'identité ;
 * reason est obligatoire pour toute modification historisée.
 */
public record MetadonneesVersion(
        PeriodeValidite validite,
        PeriodeConnaissance connaissance,
        Id actorId,
        String reason,
        String operation
) {
    public MetadonneesVersion {
        Objects.requireNonNull(validite, "La période de validité est obligatoire");
        Objects.requireNonNull(connaissance, "La période de connaissance est obligatoire");
        ModelValidation.requiredId(actorId, "L'acteur");
        reason = ModelValidation.requiredText(reason, "Le motif");
        operation = ModelValidation.requiredText(operation, "L'opération");
    }
}
