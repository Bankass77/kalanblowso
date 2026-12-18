package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

/** Rattachement géographique d'un établissement à une commune. */
public record RattachementGeographiqueEtablissement(
        Id id,
        Id etablissementId,
        Id communeId,
        PeriodeValidite validite
) {
    public RattachementGeographiqueEtablissement {
        ModelValidation.requiredId(id, "L'identifiant");
        ModelValidation.requiredId(etablissementId, "etablissementId");
        ModelValidation.requiredId(communeId, "communeId");
        if (validite == null) throw new NullPointerException("La période de validité est obligatoire");
    }
}
