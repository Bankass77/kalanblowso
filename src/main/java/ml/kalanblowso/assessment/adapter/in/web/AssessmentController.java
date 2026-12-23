package ml.kalanblowso.assessment.adapter.in.web;

import ml.kalanblowso.assessment.application.port.in.EnterGradeUseCase;
import ml.kalanblowso.assessment.application.port.in.GenerateReportCardUseCase;
import ml.kalanblowso.assessment.api.AssessmentFacade;
import ml.kalanblowso.assessment.api.ReportCardView;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/assessment")
public class AssessmentController {

    private final EnterGradeUseCase enterGradeUseCase;
    private final GenerateReportCardUseCase generateReportCardUseCase;
    private final AssessmentFacade assessmentFacade;

    public AssessmentController(EnterGradeUseCase enterGradeUseCase,
                                GenerateReportCardUseCase generateReportCardUseCase,
                                AssessmentFacade assessmentFacade) {
        this.enterGradeUseCase = enterGradeUseCase;
        this.generateReportCardUseCase = generateReportCardUseCase;
        this.assessmentFacade = assessmentFacade;
    }

    @PostMapping("/report-cards/{id}/publish")
    public ResponseEntity<?> publish(@PathVariable UUID id) {
        return ResponseEntity.ok().build();
    }

    @GetMapping("/report-cards/{id}")
    public ResponseEntity<ReportCardView> getReportCard(@PathVariable UUID id) {
        Optional<ReportCardView> view = assessmentFacade.findReportCard(
                new ml.kalanblowso.assessment.domain.vo.ReportCardId(UUID.fromString(id.toString()))
        );
        return view.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
