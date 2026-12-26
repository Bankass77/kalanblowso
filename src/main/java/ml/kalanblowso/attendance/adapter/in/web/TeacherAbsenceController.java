package ml.kalanblowso.attendance.adapter.in.web;

import ml.kalanblowso.attendance.application.port.in.TeacherAbsenceUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/teacher-absences")
public class TeacherAbsenceController {

    private final TeacherAbsenceUseCase useCase;

    public TeacherAbsenceController(TeacherAbsenceUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TeacherAbsenceUseCase.TeacherAbsenceView>> listerToutes() {
        return ResponseEntity.ok(useCase.listerToutes());
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('ENSEIGNANT')")
    public ResponseEntity<List<TeacherAbsenceUseCase.TeacherAbsenceView>> listerLesMiennes(Authentication authentication) {
        return ResponseEntity.ok(useCase.listerPourCompte(authentication.getName()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ENSEIGNANT') or hasRole('ADMIN')")
    public ResponseEntity<Void> declarer(@RequestBody TeacherAbsenceUseCase.DeclareTeacherAbsenceCmd cmd,
                                         Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (isAdmin) {
            useCase.declarer(cmd);
        } else {
            // Enseignant : l'absence est liée à son compte authentifié (pas d'identité arbitraire)
            useCase.declarerPourCompte(authentication.getName(), cmd);
        }
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> modifierStatut(@PathVariable UUID id, @RequestParam String status) {
        useCase.modifierStatut(id, status);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimer(@PathVariable UUID id) {
        useCase.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
