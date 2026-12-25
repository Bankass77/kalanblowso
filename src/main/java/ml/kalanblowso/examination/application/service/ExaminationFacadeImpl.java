package ml.kalanblowso.examination.application.service;

import ml.kalanblowso.examination.api.ExaminationFacade;
import ml.kalanblowso.examination.api.ExamResultView;
import ml.kalanblowso.examination.application.port.output.ExamResultRepository;
import ml.kalanblowso.examination.domain.vo.ExamCampaignId;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ExaminationFacadeImpl implements ExaminationFacade {

    private final ExamResultRepository examResultRepository;

    public ExaminationFacadeImpl(ExamResultRepository examResultRepository) {
        this.examResultRepository = examResultRepository;
    }

    @Override
    public Optional<List<ExamResultView>> findResults(ExamCampaignId campaignId) {
        List<ExamResultView> views = examResultRepository.findByCampaignId(campaignId.getId()).stream()
                .map(result -> new ExamResultView(
                        result.campaignId().toString(),
                        result.candidateId(),
                        result.examCode(),
                        result.score()))
                .toList();
        return Optional.of(views);
    }
}
