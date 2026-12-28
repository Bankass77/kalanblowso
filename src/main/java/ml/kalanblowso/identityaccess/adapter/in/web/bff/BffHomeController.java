package ml.kalanblowso.identityaccess.adapter.in.web.bff;

import jakarta.servlet.http.HttpServletRequest;
import ml.kalanblowso.attendance.application.port.in.AbsenceUseCase;
import ml.kalanblowso.enrollment.api.EnrollmentFacade;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterNotFoundException;
import ml.kalanblowso.identityaccess.application.port.input.AccountAccessGuard;
import ml.kalanblowso.teaching.api.TeachingFacade;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/bff/home")
public class BffHomeController {

    private final AccountAccessGuard accountAccessGuard;
    private final EnrollmentFacade enrollmentFacade;
    private final TeachingFacade teachingFacade;
    private final AbsenceUseCase absenceUseCase;

    public BffHomeController(AccountAccessGuard accountAccessGuard,
                             EnrollmentFacade enrollmentFacade,
                             TeachingFacade teachingFacade,
                             AbsenceUseCase absenceUseCase) {
        this.accountAccessGuard = accountAccessGuard;
        this.enrollmentFacade = enrollmentFacade;
        this.teachingFacade = teachingFacade;
        this.absenceUseCase = absenceUseCase;
    }

    @GetMapping("/timetable")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> timetable(@RequestParam UUID learnerId,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                       HttpServletRequest request) {
        String subject = BffSubjectResolver.resolve(request)
                .orElse(null);
        if (subject == null) {
            return ResponseEntity.status(401).body(Map.of("authenticated", false));
        }
        try {
            accountAccessGuard.assertCanReadLearner(subject, learnerId);
        } catch (EstablishmentPerimeterNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", "not_found"));
        } catch (SecurityException e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.startsWith("Sujet invalide") || msg.startsWith("Compte introuvable")) {
                return ResponseEntity.status(401).body(Map.of("authenticated", false));
            }
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
        }
        return enrollmentFacade.findCurrentClassIdForLearner(learnerId)
                .map(classId -> ResponseEntity.ok(teachingFacade.getDaySchedule(classId, date)))
                .orElseGet(() -> ResponseEntity.ok(List.of()));
    }

    @GetMapping("/absences")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> absences(@RequestParam UUID learnerId, HttpServletRequest request) {
        String subject = BffSubjectResolver.resolve(request)
                .orElse(null);
        if (subject == null) {
            return ResponseEntity.status(401).body(Map.of("authenticated", false));
        }
        try {
            accountAccessGuard.assertCanReadLearner(subject, learnerId);
        } catch (EstablishmentPerimeterNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", "not_found"));
        } catch (SecurityException e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.startsWith("Sujet invalide") || msg.startsWith("Compte introuvable")) {
                return ResponseEntity.status(401).body(Map.of("authenticated", false));
            }
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
        }
        return ResponseEntity.ok(absenceUseCase.listerAbsencesPourApprenant(learnerId));
    }

    @GetMapping("/summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> summary(@RequestParam UUID learnerId, HttpServletRequest request) {
        String subject = BffSubjectResolver.resolve(request).orElse(null);
        if (subject == null) {
            return ResponseEntity.status(401).body(Map.of("authenticated", false));
        }
        try {
            accountAccessGuard.assertCanReadLearner(subject, learnerId);
        } catch (EstablishmentPerimeterNotFoundException e) {
            return ResponseEntity.status(404).body(Map.of("error", "not_found"));
        } catch (SecurityException e) {
            String msg = e.getMessage() == null ? "" : e.getMessage();
            if (msg.startsWith("Sujet invalide") || msg.startsWith("Compte introuvable")) {
                return ResponseEntity.status(401).body(Map.of("authenticated", false));
            }
            return ResponseEntity.status(403).body(Map.of("error", "forbidden"));
        }
        var absences = absenceUseCase.listerAbsencesPourApprenant(learnerId);
        return ResponseEntity.ok(Map.of("absencesCount", absences.size()));
    }
}
