package ml.kalanblowso.attendance.adapter.in.web;

import ml.kalanblowso.attendance.application.port.in.AbsenceUseCase;
import ml.kalanblowso.attendance.application.port.in.TeacherAbsenceUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceSummaryController {

    private final AbsenceUseCase absenceUseCase;
    private final TeacherAbsenceUseCase teacherAbsenceUseCase;

    public AttendanceSummaryController(AbsenceUseCase absenceUseCase, TeacherAbsenceUseCase teacherAbsenceUseCase) {
        this.absenceUseCase = absenceUseCase;
        this.teacherAbsenceUseCase = teacherAbsenceUseCase;
    }

    @GetMapping("/summary")
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE')")
    public ResponseEntity<Map<String, Object>> summary() {
        var absences = absenceUseCase.listerAbsences();
        var teacherAbsences = teacherAbsenceUseCase.listerToutes();
        long pendingTeacherAbsences = teacherAbsences.stream().filter(a -> "DECLAREE".equalsIgnoreCase(a.status())).count();
        return ResponseEntity.ok(Map.of(
                "studentAbsences", absences.size(),
                "teacherAbsences", teacherAbsences.size(),
                "teacherAbsencesPending", pendingTeacherAbsences
        ));
    }
}
