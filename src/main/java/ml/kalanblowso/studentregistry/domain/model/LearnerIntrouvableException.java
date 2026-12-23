package ml.kalanblowso.studentregistry.domain.model;

import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

/**
 * Levee quand l'apprenant cible n'existe pas dans le registre.
 */
public class LearnerIntrouvableException extends RuntimeException {

    public LearnerIntrouvableException(LearnerId learnerId) {
        super("Learner introuvable : " + learnerId);
    }
}
