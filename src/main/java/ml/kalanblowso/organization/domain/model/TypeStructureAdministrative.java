package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

/** Référentiel configurable des types de structures administratives. */
public record TypeStructureAdministrative(
        Id id,
        String code,
        String libelle,
        String description,
        StatutReference statut
) {
    public TypeStructureAdministrative {
        ModelValidation.requiredId(id, "L'identifiant");
        code = ModelValidation.requiredText(code, "Le code");
        libelle = ModelValidation.requiredText(libelle, "Le libellé");
        description = ModelValidation.optionalText(description);
        if (statut == null) throw new NullPointerException("Le statut de référence est obligatoire");
    }
}
