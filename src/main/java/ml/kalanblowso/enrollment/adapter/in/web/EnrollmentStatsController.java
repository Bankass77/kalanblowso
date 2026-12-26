package ml.kalanblowso.enrollment.adapter.in.web;

import ml.kalanblowso.enrollment.application.port.input.EnrollmentQueryUseCase;
import ml.kalanblowso.enrollment.application.port.output.ClassAssignmentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentStatsController {

    private final EnrollmentQueryUseCase enrollmentQueryUseCase;

    public EnrollmentStatsController(EnrollmentQueryUseCase enrollmentQueryUseCase) {
        this.enrollmentQueryUseCase = enrollmentQueryUseCase;
    }

    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE')")
    public ResponseEntity<List<ClassAssignmentRepository.ClassEnrollmentCount>> countValidatedByClass(@RequestParam UUID schoolYearId) {
        return ResponseEntity.ok(enrollmentQueryUseCase.countValidatedByClass(schoolYearId));
    }

    @GetMapping("/stats/pending")
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE')")
    public ResponseEntity<List<ClassAssignmentRepository.ClassEnrollmentCount>> countPendingByClass(@RequestParam UUID schoolYearId) {
        return ResponseEntity.ok(enrollmentQueryUseCase.countPendingByClass(schoolYearId));
    }

    @GetMapping("/stats/sex")
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE')")
    public ResponseEntity<List<ClassAssignmentRepository.ClassEnrollmentSexCount>> countValidatedByClassAndSex(@RequestParam UUID schoolYearId) {
        return ResponseEntity.ok(enrollmentQueryUseCase.countValidatedByClassAndSex(schoolYearId));
    }
}
