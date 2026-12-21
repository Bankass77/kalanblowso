package ml.kalanblowso.studentregistry.api;

import ml.kalanblowso.studentregistry.application.command.CreateLearnerCmd;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

/**
 * Facade publique du module studentregistry.
 */
public interface StudentRegistryFacade {
    LearnerId creerLearner(CreateLearnerCmd cmd);
}
