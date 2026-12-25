package ml.kalanblowso.examination.application.port.output;

import ml.kalanblowso.examination.domain.model.ExamCampaign;

import java.util.Optional;
import java.util.UUID;

public interface ExamCampaignRepository {
    Optional<ExamCampaign> findById(UUID id);
    boolean existsById(UUID id);
    void save(ExamCampaign campaign);
}
