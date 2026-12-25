package ml.kalanblowso.educationreference.domain.model;

import ml.kalanblowso.educationreference.domain.vo.ReferenceId;

/**
 * Agrégat EducationOrder (ex: Fondamental, Secondaire, Superieur).
 */
public record EducationOrder(
        ReferenceId id,
        ReferenceId systemId,
        String code,
        String libelle,
        int ordre,
        boolean actif
) {
    public EducationOrder {
        ModelValidation.requiredId(id, "L'identifiant");
        ModelValidation.requiredId(systemId, "Le systeme educatif");
        code = ModelValidation.requiredText(code, "Le code");
        libelle = ModelValidation.requiredText(libelle, "Le libelle");
    }
}
