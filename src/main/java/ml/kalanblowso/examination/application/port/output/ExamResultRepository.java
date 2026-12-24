package ml.kalanblowso.examination.application.port.output;

import ml.kalanblowso.examination.domain.model.ExamResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExamResultRepository {
    Optional<ExamResult> findById(UUID id);
    boolean existsById(UUID id);
    void save(ExamResult result);
    List<ExamResult> findByCampaignId(UUID campaignId);
}
