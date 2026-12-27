package ml.kalanblowso.enrollment.adapter.in.web;

import ml.kalanblowso.enrollment.application.command.AssignClassCmd;
import ml.kalanblowso.enrollment.application.command.CreateEnrollmentCmd;
import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.application.usecases.InscriptionUseCase;
import ml.kalanblowso.enrollment.application.usecases.ValidateEnrollmentUseCase;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final InscriptionUseCase inscriptionUseCase;
    private final ValidateEnrollmentUseCase validateEnrollmentUseCase;
    private final EnrollmentRepository enrollmentRepository;

    public EnrollmentController(InscriptionUseCase inscriptionUseCase,
                                ValidateEnrollmentUseCase validateEnrollmentUseCase,
                                EnrollmentRepository enrollmentRepository) {
        this.inscriptionUseCase = inscriptionUseCase;
        this.validateEnrollmentUseCase = validateEnrollmentUseCase;
        this.enrollmentRepository = enrollmentRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE')")
    public ResponseEntity<List<Map<String, Object>>> list(@RequestParam UUID schoolYearId,
                                                          @RequestParam(required = false) EnrollmentStatus status) {
        var items = (status == null)
                ? enrollmentRepository.findBySchoolYear(schoolYearId)
                : enrollmentRepository.findBySchoolYearAndStatus(schoolYearId, status);
        return ResponseEntity.ok(items.stream().map(e -> Map.<String, Object>of(
                "id", e.id().getId().toString(),
                "learnerId", e.learnerId().toString(),
                "schoolYearId", e.schoolYearId().toString(),
                "status", e.statut().name(),
                "dateInscription", e.dateInscription().toString()
        )).toList());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> creerDossier(@RequestBody CreateEnrollmentCmd cmd) {
        EnrollmentId id = inscriptionUseCase.creerDossier(cmd);
        return ResponseEntity.ok(Map.of("id", id.getId().toString(), "status", "PENDING"));
    }

    @PostMapping("/{id}/validate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> valider(@PathVariable UUID id) {
        validateEnrollmentUseCase.valider(new EnrollmentId(id));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> annuler(@PathVariable UUID id) {
        validateEnrollmentUseCase.annuler(new EnrollmentId(id));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/assign-class")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> assignerClasse(@PathVariable UUID id, @RequestBody Map<String, String> body) {
        UUID classId = UUID.fromString(body.get("schoolClassId"));
        UUID assignmentId = inscriptionUseCase.assignerClasse(new AssignClassCmd(id, classId));
        return ResponseEntity.ok(Map.of("assignmentId", assignmentId.toString()));
    }
}
