package ml.kalanblowso.educationreference.domain.model;

import ml.kalanblowso.educationreference.domain.vo.ReferenceId;

/**
 * Agrégat StudyLevel (ex: 6e annee, 5e annee).
 */
public record StudyLevel(
        ReferenceId id,
        ReferenceId cycleId,
        String libelle,
        int ordre,
        boolean actif
) {
    public StudyLevel {
        ModelValidation.requiredId(id, "L'identifiant");
        ModelValidation.requiredId(cycleId, "Le cycle");
        libelle = ModelValidation.requiredText(libelle, "Le libelle");
    }
}
