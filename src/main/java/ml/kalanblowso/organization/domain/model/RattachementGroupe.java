package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

/** Rattachement d'un établissement à un groupe scolaire. */
public record RattachementGroupe(
        Id id,
        Id etablissementId,
        Id groupeScolaireId,
        PeriodeValidite validite
) {
    public RattachementGroupe {
        ModelValidation.requiredId(id, "L'identifiant");
        ModelValidation.requiredId(etablissementId, "etablissementId");
        ModelValidation.requiredId(groupeScolaireId, "groupeScolaireId");
        if (validite == null) throw new NullPointerException("La période de validité est obligatoire");
    }
}
