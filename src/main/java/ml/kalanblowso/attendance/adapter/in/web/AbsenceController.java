package ml.kalanblowso.attendance.adapter.in.web;

import ml.kalanblowso.attendance.application.port.in.AbsenceUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AbsenceController {

    private final AbsenceUseCase absenceUseCase;

    public AbsenceController(AbsenceUseCase absenceUseCase) {
        this.absenceUseCase = absenceUseCase;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<AbsenceUseCase.AbsenceView>> listerAbsences() {
        return ResponseEntity.ok(absenceUseCase.listerAbsences());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE') or hasRole('ENSEIGNANT')")
    public ResponseEntity<Void> creerAbsence(@RequestBody AbsenceUseCase.CreerAbsenceCmd cmd) {
        absenceUseCase.creerAbsence(cmd);
        return ResponseEntity.noContent().build();
    }
}
