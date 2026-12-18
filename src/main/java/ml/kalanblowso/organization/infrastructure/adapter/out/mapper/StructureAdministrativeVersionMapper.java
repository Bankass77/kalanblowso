package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import ml.kalanblowso.organization.domain.model.StructureAdministrative;
import ml.kalanblowso.organization.domain.model.StructureAdministrativeVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.StructureAdministrativeVersionEntity;
import org.springframework.stereotype.Component;

@Component
public class StructureAdministrativeVersionMapper {

    public StructureAdministrativeVersionEntity toEntity(StructureAdministrativeVersion domaine) {
        StructureAdministrativeVersionEntity entity = new StructureAdministrativeVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        StructureAdministrative s = domaine.snapshot();
        entity.setCode(s.code());
        entity.setNom(s.nom());
        entity.setTypeStructureAdministrativeId(s.typeStructureAdministrativeId().getId());
        entity.setStatut(s.statut());
        entity.setValiditeDebut(domaine.metadonnees().validite().debut());
        entity.setValiditeFin(domaine.metadonnees().validite().fin());
        entity.setConnaissanceDebut(domaine.metadonnees().connaissance().debut());
        entity.setConnaissanceFin(domaine.metadonnees().connaissance().fin());
        entity.setActorId(domaine.metadonnees().actorId().getId());
        entity.setReason(domaine.metadonnees().reason());
        entity.setOperation(domaine.metadonnees().operation());
        return entity;
    }

    public StructureAdministrativeVersion toDomaine(StructureAdministrativeVersionEntity entity) {
        StructureAdministrative snapshot = new StructureAdministrative(
                new Id(entity.getAggregateId()),
                entity.getCode(),
                entity.getNom(),
                new Id(entity.getTypeStructureAdministrativeId()),
                entity.getStatut()
        );
        MetadonneesVersion metadonnees = new MetadonneesVersion(
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin()),
                new PeriodeConnaissance(entity.getConnaissanceDebut(), entity.getConnaissanceFin()),
                new Id(entity.getActorId()),
                entity.getReason(),
                entity.getOperation()
        );
        return new StructureAdministrativeVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                snapshot,
                metadonnees
        );
    }
}
