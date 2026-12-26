package ml.kalanblowso.organization.adapter.in.web;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.EtablissementJpaRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/establishments")
public class EtablissementController {

    private final EtablissementJpaRepository repository;

    public EtablissementController(EtablissementJpaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('VIE_SCOLAIRE') or hasRole('ENSEIGNANT')")
    public ResponseEntity<List<Map<String, Object>>> list() {
        return ResponseEntity.ok(repository.findAll().stream()
                .map(e -> Map.<String, Object>of(
                        "id", e.getId().toString(),
                        "code", e.getCode(),
                        "nom", e.getNomOfficiel()
                ))
                .toList());
    }
}
