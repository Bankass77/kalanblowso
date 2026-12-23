package ml.kalanblowso.examination.api;

import ml.kalanblowso.examination.domain.vo.ExamCampaignId;

import java.util.List;
import java.util.Optional;

public interface ExaminationFacade {
    Optional<List<ExamResultView>> findResults(ExamCampaignId campaignId);
}
