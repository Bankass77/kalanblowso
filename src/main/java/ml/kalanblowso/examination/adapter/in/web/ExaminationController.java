package ml.kalanblowso.examination.adapter.in.web;

import ml.kalanblowso.examination.application.port.in.CreateExamCampaignUseCase;
import ml.kalanblowso.examination.application.port.in.ImportExamResultsUseCase;
import ml.kalanblowso.examination.api.ExaminationFacade;
import ml.kalanblowso.examination.api.ExamResultView;
import ml.kalanblowso.examination.domain.vo.ExamCampaignId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/examinations")
public class ExaminationController {

    private final CreateExamCampaignUseCase campaignUseCase;
    private final ImportExamResultsUseCase resultUseCase;
    private final ExaminationFacade examinationFacade;

    public ExaminationController(CreateExamCampaignUseCase campaignUseCase,
                                 ImportExamResultsUseCase resultUseCase,
                                 ExaminationFacade examinationFacade) {
        this.campaignUseCase = campaignUseCase;
        this.resultUseCase = resultUseCase;
        this.examinationFacade = examinationFacade;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ExamResultView>> listResults(
            @RequestParam UUID campaign,
            @RequestParam String learner) {
        return ResponseEntity.ok(examinationFacade.findResults(
                new ExamCampaignId(campaign)
        ).orElse(List.of()).stream()
                .filter(view -> view.candidateId().equals(learner))
                .toList());
    }
}
