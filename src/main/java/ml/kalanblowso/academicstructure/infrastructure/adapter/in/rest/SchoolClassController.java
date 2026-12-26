package ml.kalanblowso.academicstructure.infrastructure.adapter.in.rest;

import ml.kalanblowso.academicstructure.application.usecases.SchoolClassQueryUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/school-classes")
public class SchoolClassController {

    private final SchoolClassQueryUseCase schoolClassQueryUseCase;

    public SchoolClassController(SchoolClassQueryUseCase schoolClassQueryUseCase) {
        this.schoolClassQueryUseCase = schoolClassQueryUseCase;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<Map<String, Object>>> list(@RequestParam UUID establishmentId,
                                                          @RequestParam UUID schoolYearId) {
        return ResponseEntity.ok(schoolClassQueryUseCase.findClassesByEtablissement(establishmentId, schoolYearId)
                .stream().map(c -> Map.<String, Object>of(
                        "id", c.id().getId().toString(),
                        "etablissementId", c.etablissementId().toString(),
                        "codeClasse", c.codeClasse(),
                        "niveauOrdre", c.niveauOrdre(),
                        "schoolYearId", c.schoolYearId().toString(),
                        "capacite", c.capacite(),
                        "actif", c.actif()
                )).toList());
    }
}
