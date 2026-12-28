package ml.kalanblowso.studentregistry.application.usecases;

import ml.kalanblowso.studentregistry.api.LearnerView;
import ml.kalanblowso.studentregistry.application.command.CreateLearnerCmd;
import ml.kalanblowso.studentregistry.application.command.LinkGuardianCmd;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

import java.util.List;
import java.util.UUID;

public interface StudentRegistryUseCase {
    LearnerId creerLearner(CreateLearnerCmd cmd);
    void associerResponsable(LinkGuardianCmd cmd);
    List<LearnerView> findLearnersForGuardian(String type, UUID id);
    java.util.Optional<LearnerView> findLearnerByPersonRef(String type, UUID id);
}
