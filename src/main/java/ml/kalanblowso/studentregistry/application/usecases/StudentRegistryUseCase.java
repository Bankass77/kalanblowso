package ml.kalanblowso.studentregistry.application.usecases;

import ml.kalanblowso.studentregistry.application.command.CreateLearnerCmd;
import ml.kalanblowso.studentregistry.application.command.LinkGuardianCmd;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

/**
 * Cas d'usage registre des etudiants.
 */
public interface StudentRegistryUseCase {
    LearnerId creerLearner(CreateLearnerCmd cmd);
    void associerResponsable(LinkGuardianCmd cmd);
}
