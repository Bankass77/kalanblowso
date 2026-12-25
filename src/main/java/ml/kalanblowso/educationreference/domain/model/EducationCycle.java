package ml.kalanblowso.educationreference.domain.model;

import ml.kalanblowso.educationreference.domain.vo.ReferenceId;

/**
 * Agrégat EducationCycle (ex: Fondamental 1, Fondamental 2).
 */
public record EducationCycle(
        ReferenceId id,
        ReferenceId orderId,
        String code,
        String libelle,
        int dureeAnnees,
        boolean actif
) {
    public EducationCycle {
        ModelValidation.requiredId(id, "L'identifiant");
        ModelValidation.requiredId(orderId, "L'ordre d'enseignement");
        code = ModelValidation.requiredText(code, "Le code");
        libelle = ModelValidation.requiredText(libelle, "Le libelle");
    }
}
