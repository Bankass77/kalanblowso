package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import jakarta.validation.Valid;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(value = "/api/{version}/rattachements", version = "1")
public class RattachementAdapter {

    @Value("${api.paths.id:/{id}}")
    private final String idPath ;
    private final RattachementUseCase rattachementUseCase;

    public RattachementAdapter(RattachementUseCase rattachementUseCase, @Value("${api.paths.id:/{id}}") String idPath) {
        this.rattachementUseCase = rattachementUseCase;
        this.idPath = idPath;
    }

    @PostMapping("/administratifs")
    public ResponseEntity<Id> creerRattachementAdministratif(@RequestBody @Valid CreerRattachementAdministratifCmd cmd) {
        Id id = rattachementUseCase.creerRattachementAdministratif(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path(idPath).buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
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
    public ResponseEntity<Id> creerRattachementAdministratifGroupe(@RequestBody @Valid CreerRattachementAdministratifGroupeCmd cmd) {
        Id id = rattachementUseCase.creerRattachementAdministratifGroupe(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path(idPath).buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
    }

    @GetMapping("/administratifs-groupes/groupe-scolaire/{groupeScolaireId}")
    public ResponseEntity<List<RattachementAdministratifGroupeDto>> listerParGroupeScolaire(@PathVariable Id groupeScolaireId) {
        return ResponseEntity.ok(rattachementUseCase.listerRattachementsAdministratifsGroupeParGroupeScolaire(groupeScolaireId));
    }

    @PostMapping("/groupes")
    public ResponseEntity<Id> creerRattachementGroupe(@RequestBody @Valid CreerRattachementGroupeCmd cmd) {
        Id id = rattachementUseCase.creerRattachementGroupe(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path(idPath).buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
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
    public ResponseEntity<Id> creerRattachementGeographique(@RequestBody @Valid CreerRattachementGeographiqueEtablissementCmd cmd) {
        Id id = rattachementUseCase.creerRattachementGeographiqueEtablissement(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path(idPath).buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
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
    public ResponseEntity<Id> creerRelationHierarchique(@RequestBody @Valid CreerRelationHierarchiqueGeographiqueCmd cmd) {
        Id id = rattachementUseCase.creerRelationHierarchiqueGeographique(cmd);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().replaceQuery(null).path(idPath).buildAndExpand(id.getId().toString()).toUri();
        return ResponseEntity.created(location).body(id);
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
