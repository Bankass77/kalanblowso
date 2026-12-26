package ml.kalanblowso.assessment.adapter.in.web;

import ml.kalanblowso.assessment.application.port.in.EnterGradeUseCase;
import ml.kalanblowso.assessment.application.port.in.GenerateReportCardUseCase;
import ml.kalanblowso.assessment.api.AssessmentFacade;
import ml.kalanblowso.assessment.api.ReportCardView;
import ml.kalanblowso.assessment.domain.vo.ReportCardId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasRole('ADMIN') or hasRole('ENSEIGNANT')")
    public ResponseEntity<Object> publish(@PathVariable UUID id) {
        // Publication/immutabilite du bulletin non implementees (pas de statut publie sur ReportCard) :
        // 501 explicite plutot qu'un faux succes.
        return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_IMPLEMENTED).build();
    }

    @GetMapping("/report-cards/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReportCardView> getReportCard(@PathVariable UUID id) {
        Optional<ReportCardView> view = assessmentFacade.findReportCard(
                new ReportCardId(UUID.fromString(id.toString()))
        );
        return view.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
