package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/referentiels")
public class ReferentielAdapter {

    private final ReferentielUseCase referentielUseCase;

    public ReferentielAdapter(ReferentielUseCase referentielUseCase) {
        this.referentielUseCase = referentielUseCase;
    }

    @PostMapping("/types-etablissement")
    public ResponseEntity<Id> creerTypeEtablissement(@RequestBody CreerTypeEtablissementCmd cmd) {
        Id id = referentielUseCase.creerTypeEtablissement(cmd);
        return ResponseEntity.created(URI.create("/api/referentiels/types-etablissement/" + id)).body(id);
    }

    @PutMapping("/types-etablissement/{id}")
    public ResponseEntity<Void> modifierTypeEtablissement(@PathVariable Id id, @RequestBody ModifierTypeEtablissementCmd cmd) {
        ModifierTypeEtablissementCmd avecId = new ModifierTypeEtablissementCmd(
                id, cmd.code(), cmd.libelle(), cmd.description(), cmd.statut(),
                UUID.randomUUID(), "Modification via API REST", "UPDATE"
        );
        referentielUseCase.modifierTypeEtablissement(avecId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/types-structure-administrative")
    public ResponseEntity<Id> creerTypeStructureAdministrative(@RequestBody CreerTypeStructureAdministrativeCmd cmd) {
        Id id = referentielUseCase.creerTypeStructureAdministrative(cmd);
        return ResponseEntity.created(URI.create("/api/referentiels/types-structure-administrative/" + id)).body(id);
    }

    @PutMapping("/types-structure-administrative/{id}")
    public ResponseEntity<Void> modifierTypeStructureAdministrative(@PathVariable Id id, @RequestBody ModifierTypeStructureAdministrativeCmd cmd) {
        ModifierTypeStructureAdministrativeCmd avecId = new ModifierTypeStructureAdministrativeCmd(
                id, cmd.code(), cmd.libelle(), cmd.description(), cmd.statut(),
                UUID.randomUUID(), "Modification via API REST", "UPDATE"
        );
        referentielUseCase.modifierTypeStructureAdministrative(avecId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/types-unite-geographique")
    public ResponseEntity<Id> creerTypeUniteGeographique(@RequestBody CreerTypeUniteGeographiqueCmd cmd) {
        Id id = referentielUseCase.creerTypeUniteGeographique(cmd);
        return ResponseEntity.created(URI.create("/api/referentiels/types-unite-geographique/" + id)).body(id);
    }

    @PutMapping("/types-unite-geographique/{id}")
    public ResponseEntity<Void> modifierTypeUniteGeographique(@PathVariable Id id, @RequestBody ModifierTypeUniteGeographiqueCmd cmd) {
        ModifierTypeUniteGeographiqueCmd avecId = new ModifierTypeUniteGeographiqueCmd(
                id, cmd.code(), cmd.libelle(), cmd.description(), cmd.statut(),
                UUID.randomUUID(), "Modification via API REST", "UPDATE"
        );
        referentielUseCase.modifierTypeUniteGeographique(avecId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/statuts-juridiques")
    public ResponseEntity<Id> creerStatutJuridique(@RequestBody CreerStatutJuridiqueCmd cmd) {
        Id id = referentielUseCase.creerStatutJuridique(cmd);
        return ResponseEntity.created(URI.create("/api/referentiels/statuts-juridiques/" + id)).body(id);
    }

    @PutMapping("/statuts-juridiques/{id}")
    public ResponseEntity<Void> modifierStatutJuridique(@PathVariable Id id, @RequestBody ModifierStatutJuridiqueCmd cmd) {
        ModifierStatutJuridiqueCmd avecId = new ModifierStatutJuridiqueCmd(
                id, cmd.code(), cmd.libelle(), cmd.description(), cmd.statut(),
                UUID.randomUUID(), "Modification via API REST", "UPDATE"
        );
        referentielUseCase.modifierStatutJuridique(avecId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{typeReferentiel}/{id}")
    public ResponseEntity<ReferentielDto> getById(@PathVariable String typeReferentiel, @PathVariable Id id) {
        return ResponseEntity.ok(referentielUseCase.getReferentielParId(id));
    }

    @GetMapping("/{typeReferentiel}/code/{code}")
    public ResponseEntity<ReferentielDto> getByCode(@PathVariable String typeReferentiel, @PathVariable String code) {
        return ResponseEntity.ok(referentielUseCase.getReferentielParCode(code, typeReferentiel));
    }

    @GetMapping("/{typeReferentiel}")
    public ResponseEntity<List<ReferentielDto>> lister(@PathVariable String typeReferentiel) {
        return ResponseEntity.ok(referentielUseCase.listerReferentiels(typeReferentiel));
    }

    @GetMapping("/{typeReferentiel}/actifs")
    public ResponseEntity<List<ReferentielDto>> listerActifs(@PathVariable String typeReferentiel) {
        return ResponseEntity.ok(referentielUseCase.listerReferentielsActifs(typeReferentiel));
    }

    @PatchMapping("/{typeReferentiel}/{id}/activer-desactiver")
    public ResponseEntity<Void> activerDesactiver(@PathVariable String typeReferentiel, @PathVariable Id id,
                                                  @RequestParam boolean actif) {
        referentielUseCase.activerDesactiverReferentiel(new ActiverDesactiverReferentielCmd(id, actif, UUID.randomUUID(), "Activation/desactivation via API REST", "UPDATE_STATUS"));
        return ResponseEntity.noContent().build();
    }
}
