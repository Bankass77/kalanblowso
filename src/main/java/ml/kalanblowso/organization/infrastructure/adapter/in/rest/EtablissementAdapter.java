package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import jakarta.validation.Valid;
import ml.kalanblowso.organization.application.usecases.EtablissementUseCase;
import ml.kalanblowso.organization.application.command.CreerEtablissementCmd;
import ml.kalanblowso.organization.application.command.ModifierEtablissementCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutEtablissementCmd;
import ml.kalanblowso.organization.domain.dto.EtablissementDto;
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
@RequestMapping(value = "/api/{version}/etablissements", version = "1")
public class EtablissementAdapter {

    private final EtablissementUseCase etablissementUseCase;

    public EtablissementAdapter(EtablissementUseCase etablissementUseCase) {
        this.etablissementUseCase = etablissementUseCase;
    }

    @PostMapping(version = "1")
    public ResponseEntity<Id> creer(@RequestBody @Valid CreerEtablissementCmd cmd) {
        Id id = etablissementUseCase.creerEtablissement(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path("/{id}").buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> modifier(@PathVariable Id id, @RequestBody @Valid ModifierEtablissementCmd cmd) {
        ModifierEtablissementCmd avecId = new ModifierEtablissementCmd(
                id, cmd.code(), cmd.nomOfficiel(), cmd.nomUsuel(), cmd.adresse(),
                cmd.latitude(), cmd.longitude(), cmd.typeEtablissementId(),
                cmd.statutJuridiqueId(), cmd.statut(),
                UUID.randomUUID(), "Modification via API REST", "UPDATE"
        );
        etablissementUseCase.modifierEtablissement(avecId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable @NonNull Id id) {
        etablissementUseCase.supprimerEtablissement(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/statut")
    public ResponseEntity<Void> changerStatut(@PathVariable Id id, @RequestBody @Valid ChangerStatutEtablissementCmd cmd) {
        ChangerStatutEtablissementCmd avecId = new ChangerStatutEtablissementCmd(
                id, cmd.statut(), UUID.randomUUID(), "Changement de statut via API REST", "UPDATE_STATUS"
        );
        etablissementUseCase.changerStatutEtablissement(avecId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EtablissementDto> getById(@PathVariable Id id) {
        return ResponseEntity.ok(etablissementUseCase.getEtablissementParId(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<EtablissementDto> getByCode(@PathVariable @NonNull String code) {
        return ResponseEntity.ok(etablissementUseCase.getEtablissementParCode(code));
    }

    @GetMapping
    public ResponseEntity<PageResult<EtablissementDto>> lister(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(etablissementUseCase.listerEtablissements(PageRequest.of(page, size)));
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<EtablissementDto>> listerParStatut(@PathVariable @NonNull String statut) {
        return ResponseEntity.ok(etablissementUseCase.listerEtablissementsParStatut(statut));
    }
}
