package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import jakarta.validation.Valid;
import ml.kalanblowso.organization.application.usecases.GroupeScolaireUseCase;
import ml.kalanblowso.organization.application.command.CreerGroupeScolaireCmd;
import ml.kalanblowso.organization.application.command.ModifierGroupeScolaireCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutGroupeScolaireCmd;
import ml.kalanblowso.organization.domain.dto.GroupeScolaireDto;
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
@RequestMapping(value = "/api/{version}/groupes-scolaires", version = "1")
public class GroupeScolaireAdapter {

    private final GroupeScolaireUseCase groupeScolaireUseCase;

    public GroupeScolaireAdapter(GroupeScolaireUseCase groupeScolaireUseCase) {
        this.groupeScolaireUseCase = groupeScolaireUseCase;
    }

    @PostMapping
    public ResponseEntity<Id> creer(@RequestBody @Valid CreerGroupeScolaireCmd cmd) {
        Id id = groupeScolaireUseCase.creerGroupeScolaire(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path("/{id}").buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> modifier(@PathVariable Id id, @RequestBody @Valid ModifierGroupeScolaireCmd cmd) {
        ModifierGroupeScolaireCmd avecId = new ModifierGroupeScolaireCmd(
                id, cmd.code(), cmd.nomOfficiel(), cmd.nomUsuel(), cmd.statut(),
                UUID.randomUUID(), "Modification via API REST", "UPDATE"
        );
        groupeScolaireUseCase.modifierGroupeScolaire(avecId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Id id) {
        groupeScolaireUseCase.supprimerGroupeScolaire(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/statut")
    public ResponseEntity<Void> changerStatut(@PathVariable Id id, @RequestBody @Valid ChangerStatutGroupeScolaireCmd cmd) {
        ChangerStatutGroupeScolaireCmd avecId = new ChangerStatutGroupeScolaireCmd(
                id, cmd.statut(), UUID.randomUUID(), "Changement de statut via API REST", "UPDATE_STATUS"
        );
        groupeScolaireUseCase.changerStatutGroupeScolaire(avecId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<GroupeScolaireDto> getById(@PathVariable Id id) {
        return ResponseEntity.ok(groupeScolaireUseCase.getGroupeScolaireParId(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<GroupeScolaireDto> getByCode(@PathVariable @NonNull String code) {
        return ResponseEntity.ok(groupeScolaireUseCase.getGroupeScolaireParCode(code));
    }

    @GetMapping
    public ResponseEntity<PageResult<GroupeScolaireDto>> lister(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(groupeScolaireUseCase.listerGroupesScolaires(PageRequest.of(page, size)));
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<GroupeScolaireDto>> listerParStatut(@PathVariable @NonNull String statut) {
        return ResponseEntity.ok(groupeScolaireUseCase.listerGroupesScolairesParStatut(statut));
    }
}
