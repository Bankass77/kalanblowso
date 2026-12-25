package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import jakarta.validation.Valid;
import ml.kalanblowso.organization.application.usecases.ReferentielUseCase;
import ml.kalanblowso.organization.application.command.CreerTypeEtablissementCmd;
import ml.kalanblowso.organization.application.command.ModifierTypeEtablissementCmd;
import ml.kalanblowso.organization.application.command.CreerTypeStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ModifierTypeStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.CreerTypeUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierTypeUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.CreerStatutJuridiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierStatutJuridiqueCmd;
import ml.kalanblowso.organization.application.command.ActiverDesactiverReferentielCmd;
import ml.kalanblowso.organization.domain.dto.ReferentielDto;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/{version}/referentiels", version = "1")
public class ReferentielAdapter {

    public static final String MODIFICATION_VIA_API_REST = "Modification via API REST";
    public static final String UPDATE = "UPDATE";
    private static final String ID_PATH = "/{id}";
    private final ReferentielUseCase referentielUseCase;

    public ReferentielAdapter(ReferentielUseCase referentielUseCase) {
        this.referentielUseCase = referentielUseCase;
    }

    @PostMapping("/types-etablissement")
    public ResponseEntity<Id> creerTypeEtablissement(@RequestBody @Valid CreerTypeEtablissementCmd cmd) {
        Id id = referentielUseCase.creerTypeEtablissement(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path(ID_PATH).buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
    }

    @PutMapping("/types-etablissement/{id}")
    public ResponseEntity<Void> modifierTypeEtablissement(@PathVariable Id id, @RequestBody @Valid ModifierTypeEtablissementCmd cmd) {
        ModifierTypeEtablissementCmd avecId = new ModifierTypeEtablissementCmd(
                id, cmd.code(), cmd.libelle(), cmd.description(), cmd.statut(),
                UUID.randomUUID(), MODIFICATION_VIA_API_REST, UPDATE
        );
        referentielUseCase.modifierTypeEtablissement(avecId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/types-structure-administrative")
    public ResponseEntity<Id> creerTypeStructureAdministrative(@RequestBody @Valid CreerTypeStructureAdministrativeCmd cmd) {
        Id id = referentielUseCase.creerTypeStructureAdministrative(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path(ID_PATH).buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
    }

    @PutMapping("/types-structure-administrative/{id}")
    public ResponseEntity<Void> modifierTypeStructureAdministrative(@PathVariable Id id, @RequestBody @Valid ModifierTypeStructureAdministrativeCmd cmd) {
        ModifierTypeStructureAdministrativeCmd avecId = new ModifierTypeStructureAdministrativeCmd(
                id, cmd.code(), cmd.libelle(), cmd.description(), cmd.statut(),
                UUID.randomUUID(), MODIFICATION_VIA_API_REST, UPDATE
        );
        referentielUseCase.modifierTypeStructureAdministrative(avecId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/types-unite-geographique")
    public ResponseEntity<Id> creerTypeUniteGeographique(@RequestBody @Valid CreerTypeUniteGeographiqueCmd cmd) {
        Id id = referentielUseCase.creerTypeUniteGeographique(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path(ID_PATH).buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
    }

    @PutMapping("/types-unite-geographique/{id}")
    public ResponseEntity<Void> modifierTypeUniteGeographique(@PathVariable Id id, @RequestBody @Valid ModifierTypeUniteGeographiqueCmd cmd) {
        ModifierTypeUniteGeographiqueCmd avecId = new ModifierTypeUniteGeographiqueCmd(
                id, cmd.code(), cmd.libelle(), cmd.description(), cmd.statut(),
                UUID.randomUUID(), MODIFICATION_VIA_API_REST, UPDATE
        );
        referentielUseCase.modifierTypeUniteGeographique(avecId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/statuts-juridiques")
    public ResponseEntity<Id> creerStatutJuridique(@RequestBody @Valid CreerStatutJuridiqueCmd cmd) {
        Id id = referentielUseCase.creerStatutJuridique(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path(ID_PATH).buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
    }

    @PutMapping("/statuts-juridiques/{id}")
    public ResponseEntity<Void> modifierStatutJuridique(@PathVariable Id id, @RequestBody @Valid ModifierStatutJuridiqueCmd cmd) {
        ModifierStatutJuridiqueCmd avecId = new ModifierStatutJuridiqueCmd(
                id, cmd.code(), cmd.libelle(), cmd.description(), cmd.statut(),
                UUID.randomUUID(), MODIFICATION_VIA_API_REST, UPDATE
        );
        referentielUseCase.modifierStatutJuridique(avecId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{typeReferentiel}/{id}")
    public ResponseEntity<ReferentielDto> getById(@PathVariable String typeReferentiel, @PathVariable Id id) {
        return ResponseEntity.ok(referentielUseCase.getReferentielParId(id));
    }

    @GetMapping("/{typeReferentiel}/code/{code}")
    public ResponseEntity<ReferentielDto> getByCode(@PathVariable @NonNull String typeReferentiel, @PathVariable @NonNull String code) {
        return ResponseEntity.ok(referentielUseCase.getReferentielParCode(code, typeReferentiel));
    }

    @GetMapping("/{typeReferentiel}")
    public ResponseEntity<PageResult<ReferentielDto>> lister(
            @PathVariable String typeReferentiel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(referentielUseCase.listerReferentiels(typeReferentiel, PageRequest.of(page, size)));
    }

    @GetMapping("/{typeReferentiel}/actifs")
    public ResponseEntity<PageResult<ReferentielDto>> listerActifs(
            @PathVariable String typeReferentiel,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(referentielUseCase.listerReferentielsActifs(typeReferentiel, PageRequest.of(page, size)));
    }

    @PatchMapping("/{typeReferentiel}/{id}/activer-desactiver")
    public ResponseEntity<Void> activerDesactiver(@PathVariable String typeReferentiel, @PathVariable Id id,
                                                  @RequestParam boolean actif) {
        referentielUseCase.activerDesactiverReferentiel(new ActiverDesactiverReferentielCmd(id, actif, UUID.randomUUID(), "Activation/desactivation via API REST", "UPDATE_STATUS"));
        return ResponseEntity.noContent().build();
    }
}
