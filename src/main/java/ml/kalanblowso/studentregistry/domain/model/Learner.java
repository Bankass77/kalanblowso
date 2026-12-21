package ml.kalanblowso.studentregistry.domain.model;

import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

/**
 * Agrégat Learner (dossier apprenant stable).
 */
public record Learner(
        LearnerId id,
        Person personne,
        String matricule,
        boolean statutActif
) {
    public Learner {
        ModelValidation.requiredId(id, "L'identifiant");
        ModelValidation.requiredPerson(personne, "La personne");
        matricule = ModelValidation.requiredText(matricule, "Le matricule");
    }
}
