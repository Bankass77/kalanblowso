package ml.kalanblowso.studentregistry.api;

import ml.kalanblowso.studentregistry.application.command.CreateLearnerCmd;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

import java.util.List;
import java.util.UUID;

/**
 * Facade publique du module studentregistry.
 */
public interface StudentRegistryFacade {
    LearnerId creerLearner(CreateLearnerCmd cmd);
    List<LearnerView> findLearnersForGuardian(String type, UUID id);
    java.util.Optional<LearnerView> findLearnerByPersonRef(String type, UUID id);
}
