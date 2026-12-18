package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import ml.kalanblowso.organization.application.usecases.RattachementUseCase;
import ml.kalanblowso.organization.application.command.CreerRattachementAdministratifCmd;
import ml.kalanblowso.organization.application.command.CreerRattachementAdministratifGroupeCmd;
import ml.kalanblowso.organization.application.command.CreerRattachementGroupeCmd;
import ml.kalanblowso.organization.application.command.CreerRattachementGeographiqueEtablissementCmd;
import ml.kalanblowso.organization.application.command.CreerRelationHierarchiqueGeographiqueCmd;
import ml.kalanblowso.organization.application.command.SupprimerRattachementCmd;
import ml.kalanblowso.organization.domain.dto.RattachementAdministratifDto;
import ml.kalanblowso.organization.domain.dto.RattachementAdministratifGroupeDto;
import ml.kalanblowso.organization.domain.dto.RattachementGroupeDto;
import ml.kalanblowso.organization.domain.dto.RattachementGeographiqueEtablissementDto;
import ml.kalanblowso.organization.domain.dto.RelationHierarchiqueGeographiqueDto;
import ml.kalanblowso.organization.domain.vo.Id;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rattachements")
public class RattachementAdapter {

    private final RattachementUseCase rattachementUseCase;

    public RattachementAdapter(RattachementUseCase rattachementUseCase) {
        this.rattachementUseCase = rattachementUseCase;
    }

    @PostMapping("/administratifs")
    public ResponseEntity<Id> creerRattachementAdministratif(@RequestBody CreerRattachementAdministratifCmd cmd) {
        Id id = rattachementUseCase.creerRattachementAdministratif(cmd);
        return ResponseEntity.created(URI.create("/api/rattachements/administratifs/" + id)).body(id);
    }

    @GetMapping("/administratifs/etablissement/{etablissementId}")
    public ResponseEntity<List<RattachementAdministratifDto>> listerParEtablissement(@PathVariable Id etablissementId) {
        return ResponseEntity.ok(rattachementUseCase.listerRattachementsAdministratifsParEtablissement(etablissementId));
    }

    @GetMapping("/administratifs/structure/{structureId}")
    public ResponseEntity<List<RattachementAdministratifDto>> listerParStructure(@PathVariable Id structureId) {
        return ResponseEntity.ok(rattachementUseCase.listerRattachementsAdministratifsParStructure(structureId));
    }

    @PostMapping("/administratifs-groupes")
    public ResponseEntity<Id> creerRattachementAdministratifGroupe(@RequestBody CreerRattachementAdministratifGroupeCmd cmd) {
        Id id = rattachementUseCase.creerRattachementAdministratifGroupe(cmd);
        return ResponseEntity.created(URI.create("/api/rattachements/administratifs-groupes/" + id)).body(id);
    }

    @GetMapping("/administratifs-groupes/groupe-scolaire/{groupeScolaireId}")
    public ResponseEntity<List<RattachementAdministratifGroupeDto>> listerParGroupeScolaire(@PathVariable Id groupeScolaireId) {
        return ResponseEntity.ok(rattachementUseCase.listerRattachementsAdministratifsGroupeParGroupeScolaire(groupeScolaireId));
    }

    @PostMapping("/groupes")
    public ResponseEntity<Id> creerRattachementGroupe(@RequestBody CreerRattachementGroupeCmd cmd) {
        Id id = rattachementUseCase.creerRattachementGroupe(cmd);
        return ResponseEntity.created(URI.create("/api/rattachements/groupes/" + id)).body(id);
    }

    @GetMapping("/groupes/etablissement/{etablissementId}")
    public ResponseEntity<List<RattachementGroupeDto>> listerGroupesParEtablissement(@PathVariable Id etablissementId) {
        return ResponseEntity.ok(rattachementUseCase.listerRattachementsGroupesParEtablissement(etablissementId));
    }

    @GetMapping("/groupes/groupe-scolaire/{groupeScolaireId}")
    public ResponseEntity<List<RattachementGroupeDto>> listerGroupesParGroupeScolaire(@PathVariable Id groupeScolaireId) {
        return ResponseEntity.ok(rattachementUseCase.listerRattachementsGroupesParGroupeScolaire(groupeScolaireId));
    }

    @PostMapping("/geographiques")
    public ResponseEntity<Id> creerRattachementGeographique(@RequestBody CreerRattachementGeographiqueEtablissementCmd cmd) {
        Id id = rattachementUseCase.creerRattachementGeographiqueEtablissement(cmd);
        return ResponseEntity.created(URI.create("/api/rattachements/geographiques/" + id)).body(id);
    }

    @GetMapping("/geographiques/etablissement/{etablissementId}")
    public ResponseEntity<List<RattachementGeographiqueEtablissementDto>> listerGeographiquesParEtablissement(@PathVariable Id etablissementId) {
        return ResponseEntity.ok(rattachementUseCase.listerRattachementsGeographiquesParEtablissement(etablissementId));
    }

    @GetMapping("/geographiques/commune/{communeId}")
    public ResponseEntity<List<RattachementGeographiqueEtablissementDto>> listerGeographiquesParCommune(@PathVariable Id communeId) {
        return ResponseEntity.ok(rattachementUseCase.listerRattachementsGeographiquesParCommune(communeId));
    }

    @PostMapping("/relations-hierarchiques")
    public ResponseEntity<Id> creerRelationHierarchique(@RequestBody CreerRelationHierarchiqueGeographiqueCmd cmd) {
        Id id = rattachementUseCase.creerRelationHierarchiqueGeographique(cmd);
        return ResponseEntity.created(URI.create("/api/rattachements/relations-hierarchiques/" + id)).body(id);
    }

    @GetMapping("/relations-hierarchiques/parent/{uniteParentId}")
    public ResponseEntity<List<RelationHierarchiqueGeographiqueDto>> listerRelationsParParent(@PathVariable Id uniteParentId) {
        return ResponseEntity.ok(rattachementUseCase.listerRelationsHierarchiquesParParent(uniteParentId));
    }

    @GetMapping("/relations-hierarchiques/enfant/{uniteEnfantId}")
    public ResponseEntity<List<RelationHierarchiqueGeographiqueDto>> listerRelationsParEnfant(@PathVariable Id uniteEnfantId) {
        return ResponseEntity.ok(rattachementUseCase.listerRelationsHierarchiquesParEnfant(uniteEnfantId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Id id) {
        rattachementUseCase.supprimerRattachement(new SupprimerRattachementCmd(id, UUID.randomUUID(), "Suppression via API REST", "DELETE"));
        return ResponseEntity.noContent().build();
    }
}
