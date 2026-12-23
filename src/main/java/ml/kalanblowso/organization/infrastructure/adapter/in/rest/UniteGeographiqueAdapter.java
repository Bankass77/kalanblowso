package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import jakarta.validation.Valid;
import ml.kalanblowso.organization.application.usecases.UniteGeographiqueUseCase;
import ml.kalanblowso.organization.application.command.CreerUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutUniteGeographiqueCmd;
import ml.kalanblowso.organization.domain.dto.UniteGeographiqueDto;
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
@RequestMapping(value = "/api/{version}/unites-geographiques", version = "1")
public class UniteGeographiqueAdapter {

    private final UniteGeographiqueUseCase uniteGeographiqueUseCase;

    public UniteGeographiqueAdapter(UniteGeographiqueUseCase uniteGeographiqueUseCase) {
        this.uniteGeographiqueUseCase = uniteGeographiqueUseCase;
    }

    @PostMapping
    public ResponseEntity<Id> creer(@RequestBody @Valid CreerUniteGeographiqueCmd cmd) {
        Id id = uniteGeographiqueUseCase.creerUniteGeographique(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path("/{id}").buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> modifier(@PathVariable Id id, @RequestBody @Valid ModifierUniteGeographiqueCmd cmd) {
        ModifierUniteGeographiqueCmd avecId = new ModifierUniteGeographiqueCmd(
                id, cmd.code(), cmd.nom(), cmd.typeUniteGeographiqueId(), cmd.statut(),
                UUID.randomUUID(), "Modification via API REST", "UPDATE"
        );
        uniteGeographiqueUseCase.modifierUniteGeographique(avecId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Id id) {
        uniteGeographiqueUseCase.supprimerUniteGeographique(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/statut")
    public ResponseEntity<Void> changerStatut(@PathVariable Id id, @RequestBody @Valid ChangerStatutUniteGeographiqueCmd cmd) {
        ChangerStatutUniteGeographiqueCmd avecId = new ChangerStatutUniteGeographiqueCmd(
                id, cmd.statut(), UUID.randomUUID(), "Changement de statut via API REST", "UPDATE_STATUS"
        );
        uniteGeographiqueUseCase.changerStatutUniteGeographique(avecId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UniteGeographiqueDto> getById(@PathVariable Id id) {
        return ResponseEntity.ok(uniteGeographiqueUseCase.getUniteGeographiqueParId(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<UniteGeographiqueDto> getByCode(@PathVariable @NonNull String code) {
        return ResponseEntity.ok(uniteGeographiqueUseCase.getUniteGeographiqueParCode(code));
    }

    @GetMapping
    public ResponseEntity<PageResult<UniteGeographiqueDto>> lister(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(uniteGeographiqueUseCase.listerUnitesGeographiques(PageRequest.of(page, size)));
    }

    @GetMapping("/type/{typeId}")
    public ResponseEntity<List<UniteGeographiqueDto>> listerParType(@PathVariable Id typeId) {
        return ResponseEntity.ok(uniteGeographiqueUseCase.listerUnitesGeographiquesParType(typeId));
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<UniteGeographiqueDto>> listerParStatut(@PathVariable @NonNull String statut) {
        return ResponseEntity.ok(uniteGeographiqueUseCase.listerUnitesGeographiquesParStatut(statut));
    }
}
