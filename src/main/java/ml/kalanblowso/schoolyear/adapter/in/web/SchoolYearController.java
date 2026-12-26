package ml.kalanblowso.schoolyear.adapter.in.web;

import ml.kalanblowso.schoolyear.application.port.input.SchoolYearQueryUseCase;
import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/school-years")
public class SchoolYearController {

    private final SchoolYearQueryUseCase queryUseCase;

    public SchoolYearController(SchoolYearQueryUseCase queryUseCase) {
        this.queryUseCase = queryUseCase;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<Map<String, Object>>> list(@RequestParam(required = false) UUID etablissementId) {
        List<SchoolYear> years = etablissementId == null ? queryUseCase.listAll() : queryUseCase.listByEtablissement(etablissementId);
        return ResponseEntity.ok(years.stream().map(y -> Map.<String, Object>of(
                "id", y.id().getId().toString(),
                "etablissementId", y.etablissementId().toString(),
                "libelle", y.libelle(),
                "dateDebut", y.dateDebut().toString(),
                "dateFin", y.dateFin().toString(),
                "actif", y.actif(),
                "cloturee", y.cloturee()
        )).toList());
    }
}
