package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import jakarta.validation.Valid;
import ml.kalanblowso.organization.application.usecases.StructureAdministrativeUseCase;
import ml.kalanblowso.organization.application.command.CreerStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ModifierStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutStructureAdministrativeCmd;
import ml.kalanblowso.organization.domain.dto.StructureAdministrativeDto;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/{version}/structures-administratives", version = "1")
public class StructureAdministrativeAdapter {

    private final StructureAdministrativeUseCase structureAdministrativeUseCase;

    public StructureAdministrativeAdapter(StructureAdministrativeUseCase structureAdministrativeUseCase) {
        this.structureAdministrativeUseCase = structureAdministrativeUseCase;
    }

    @PostMapping
    public ResponseEntity<Id> creer(@RequestBody @Valid CreerStructureAdministrativeCmd cmd) {
        Id id = structureAdministrativeUseCase.creerStructureAdministrative(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path("/{id}").buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> modifier(@PathVariable Id id, @RequestBody @Valid ModifierStructureAdministrativeCmd cmd) {
        ModifierStructureAdministrativeCmd avecId = new ModifierStructureAdministrativeCmd(
                id, cmd.code(), cmd.nom(), cmd.typeStructureAdministrativeId(), cmd.statut(),
                UUID.randomUUID(), "Modification via API REST", "UPDATE"
        );
        structureAdministrativeUseCase.modifierStructureAdministrative(avecId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Id id) {
        structureAdministrativeUseCase.supprimerStructureAdministrative(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/statut")
    public ResponseEntity<Void> changerStatut(@PathVariable Id id, @RequestBody @Valid ChangerStatutStructureAdministrativeCmd cmd) {
        ChangerStatutStructureAdministrativeCmd avecId = new ChangerStatutStructureAdministrativeCmd(
                id, cmd.statut(), UUID.randomUUID(), "Changement de statut via API REST", "UPDATE_STATUS"
        );
        structureAdministrativeUseCase.changerStatutStructureAdministrative(avecId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<StructureAdministrativeDto> getById(@PathVariable Id id) {
        return ResponseEntity.ok(structureAdministrativeUseCase.getStructureAdministrativeParId(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<StructureAdministrativeDto> getByCode(@PathVariable @NonNull String code) {
        return ResponseEntity.ok(structureAdministrativeUseCase.getStructureAdministrativeParCode(code));
    }

    @GetMapping
    public ResponseEntity<PageResult<StructureAdministrativeDto>> lister(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(structureAdministrativeUseCase.listerStructuresAdministratives(PageRequest.of(page, size)));
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<StructureAdministrativeDto>> listerParStatut(@PathVariable  @NonNull String statut) {
        return ResponseEntity.ok(structureAdministrativeUseCase.listerStructuresAdministrativesParStatut(statut));
    }
}
