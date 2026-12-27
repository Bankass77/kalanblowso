package ml.kalanblowso.academicstructure.domain.model;

import ml.kalanblowso.academicstructure.domain.vo.PedagogicalGroupId;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;

/**
 * Groupe pédagogique : subdivision d'une classe. N'est pas une classe indépendante.
 */
public record PedagogicalGroup(
        PedagogicalGroupId id,
        SchoolClassId schoolClassId,
        String code,
        String libelle,
        boolean actif
) {
    public PedagogicalGroup {
        ModelValidation.requiredId(id, "L'identifiant du groupe");
        ModelValidation.requiredId(schoolClassId, "La classe");
        code = ModelValidation.requiredText(code, "Le code du groupe");
        libelle = ModelValidation.requiredText(libelle, "Le libellé du groupe");
    }
}
