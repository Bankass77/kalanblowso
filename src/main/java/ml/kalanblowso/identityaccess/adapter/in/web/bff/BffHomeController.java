package ml.kalanblowso.identityaccess.adapter.in.web.bff;

import jakarta.servlet.http.HttpServletRequest;
import ml.kalanblowso.enrollment.api.EnrollmentFacade;
import ml.kalanblowso.identityaccess.application.port.input.AccountAccessGuard;
import ml.kalanblowso.teaching.api.TeachingFacade;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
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

    public BffHomeController(AccountAccessGuard accountAccessGuard,
                             EnrollmentFacade enrollmentFacade,
                             TeachingFacade teachingFacade) {
        this.accountAccessGuard = accountAccessGuard;
        this.enrollmentFacade = enrollmentFacade;
        this.teachingFacade = teachingFacade;
    }

    @GetMapping("/timetable")
    public ResponseEntity<?> timetable(@RequestParam UUID learnerId,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                       HttpServletRequest request) {
        String subject = BffSubjectResolver.resolve(request)
                .orElse(null);
        if (subject == null) {
            return ResponseEntity.status(401).body(Map.of("authenticated", false));
        }
        accountAccessGuard.assertCanReadLearner(subject, learnerId);
        return enrollmentFacade.findCurrentClassIdForLearner(learnerId)
                .map(classId -> ResponseEntity.ok(teachingFacade.getDaySchedule(classId, date)))
                .orElseGet(() -> ResponseEntity.ok(List.of()));
    }
}
