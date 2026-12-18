package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

/** Rattachement administratif direct d'un groupe scolaire. */
public record RattachementAdministratifGroupe(
        Id id,
        Id groupeScolaireId,
        Id structureAdministrativeId,
        PeriodeValidite validite
) {
    public RattachementAdministratifGroupe {
        ModelValidation.requiredId(id, "L'identifiant");
        ModelValidation.requiredId(groupeScolaireId, "groupeScolaireId");
        ModelValidation.requiredId(structureAdministrativeId, "structureAdministrativeId");
        if (validite == null) throw new NullPointerException("La période de validité est obligatoire");
    }
}
