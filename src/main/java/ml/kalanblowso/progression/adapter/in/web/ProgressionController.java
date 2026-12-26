package ml.kalanblowso.progression.adapter.in.web;

import ml.kalanblowso.progression.application.port.in.CreateProgressionCampaignUseCase;
import ml.kalanblowso.progression.application.port.in.RecordProgressionDecisionUseCase;
import ml.kalanblowso.progression.api.ProgressionFacade;
import ml.kalanblowso.progression.api.ProgressionDecisionView;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/progression")
public class ProgressionController {

    private final CreateProgressionCampaignUseCase campaignUseCase;
    private final RecordProgressionDecisionUseCase decisionUseCase;
    private final ProgressionFacade progressionFacade;

    public ProgressionController(CreateProgressionCampaignUseCase campaignUseCase,
                                 RecordProgressionDecisionUseCase decisionUseCase,
                                 ProgressionFacade progressionFacade) {
        this.campaignUseCase = campaignUseCase;
        this.decisionUseCase = decisionUseCase;
        this.progressionFacade = progressionFacade;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ProgressionDecisionView>> listDecisions(
            @RequestParam UUID campaign,
            @RequestParam String learner) {
        return ResponseEntity.ok(progressionFacade.findDecisions(campaign).orElse(List.of()).stream()
                .filter(view -> view.learnerId().equals(learner))
                .toList());
    }
}
