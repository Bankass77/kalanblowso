package ml.kalanblowso.educationreference.domain.model;

import ml.kalanblowso.educationreference.domain.vo.ReferenceId;

/**
 * Agrégat EducationSystem.
 */
public record EducationSystem(
        ReferenceId id,
        String code,
        String nom,
        String pays,
        boolean actif
) {
    public EducationSystem {
        ModelValidation.requiredId(id, "L'identifiant");
        code = ModelValidation.requiredText(code, "Le code");
        nom = ModelValidation.requiredText(nom, "Le nom");
        pays = ModelValidation.requiredText(pays, "Le pays");
    }
}
