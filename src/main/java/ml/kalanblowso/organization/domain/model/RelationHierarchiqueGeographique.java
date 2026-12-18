package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

/** Relation hiérarchique entre deux unités géographiques. */
public record RelationHierarchiqueGeographique(
        Id id,
        Id uniteParentId,
        Id uniteEnfantId,
        PeriodeValidite validite
) {
    public RelationHierarchiqueGeographique {
        ModelValidation.requiredId(id, "L'identifiant");
        ModelValidation.requiredId(uniteParentId, "uniteParentId");
        ModelValidation.requiredId(uniteEnfantId, "uniteEnfantId");
        if (uniteParentId.equals(uniteEnfantId)) {
            throw new IllegalArgumentException("Les deux extrémités de la relation doivent être différentes");
        }
        if (validite == null) throw new NullPointerException("La période de validité est obligatoire");
    }
}
