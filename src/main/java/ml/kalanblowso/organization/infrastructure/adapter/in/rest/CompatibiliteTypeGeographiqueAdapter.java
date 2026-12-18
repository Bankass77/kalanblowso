package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import ml.kalanblowso.organization.application.usecases.CompatibiliteTypeGeographiqueUseCase;
import ml.kalanblowso.organization.application.command.CreerCompatibiliteTypeGeographiqueCmd;
import ml.kalanblowso.organization.application.command.SupprimerCompatibiliteTypeGeographiqueCmd;
import ml.kalanblowso.organization.domain.vo.Id;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/compatibilites-types-geographiques")
public class CompatibiliteTypeGeographiqueAdapter {

    private final CompatibiliteTypeGeographiqueUseCase compatibiliteTypeGeographiqueUseCase;

    public CompatibiliteTypeGeographiqueAdapter(CompatibiliteTypeGeographiqueUseCase compatibiliteTypeGeographiqueUseCase) {
        this.compatibiliteTypeGeographiqueUseCase = compatibiliteTypeGeographiqueUseCase;
    }

    @PostMapping
    public ResponseEntity<Id> creer(@RequestBody CreerCompatibiliteTypeGeographiqueCmd cmd) {
        Id id = compatibiliteTypeGeographiqueUseCase.creerCompatibilite(cmd);
        return ResponseEntity.created(URI.create("/api/compatibilites-types-geographiques/" + id)).body(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Id id) {
        compatibiliteTypeGeographiqueUseCase.supprimerCompatibilite(new SupprimerCompatibiliteTypeGeographiqueCmd(id, UUID.randomUUID(), "Suppression via API REST", "DELETE"));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/compatible")
    public ResponseEntity<Boolean> estCompatible(@RequestParam Id typeParentId, @RequestParam Id typeEnfantId) {
        return ResponseEntity.ok(compatibiliteTypeGeographiqueUseCase.estCompatible(typeParentId, typeEnfantId));
    }

    @GetMapping("/types-parents/{typeEnfantId}")
    public ResponseEntity<List<Id>> listerTypesParents(@PathVariable Id typeEnfantId) {
        return ResponseEntity.ok(compatibiliteTypeGeographiqueUseCase.listerTypesParents(typeEnfantId));
    }

    @GetMapping("/types-enfants/{typeParentId}")
    public ResponseEntity<List<Id>> listerTypesEnfants(@PathVariable Id typeParentId) {
        return ResponseEntity.ok(compatibiliteTypeGeographiqueUseCase.listerTypesEnfants(typeParentId));
    }
}
