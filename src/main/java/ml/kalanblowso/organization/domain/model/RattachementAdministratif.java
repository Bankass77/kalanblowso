package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

import java.util.UUID;

/** Rattachement administratif direct d'un établissement. */
public record RattachementAdministratif(
        Id id,
        Id etablissementId,
        Id structureAdministrativeId,
        PeriodeValidite validite
) {
    public RattachementAdministratif {
        ModelValidation.requiredId(id, "L'identifiant");
        ModelValidation.requiredId(etablissementId, "etablissementId");
        ModelValidation.requiredId(structureAdministrativeId, "structureAdministrativeId");
        if (validite == null) throw new NullPointerException("La période de validité est obligatoire");
    }
}
