package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.RelationHierarchiqueGeographique;
import ml.kalanblowso.organization.domain.model.RelationHierarchiqueGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RelationHierarchiqueGeographiqueVersionEntity;
import org.springframework.stereotype.Component;

@Component
public class RelationHierarchiqueGeographiqueVersionMapper {

    public RelationHierarchiqueGeographiqueVersionEntity toEntity(RelationHierarchiqueGeographiqueVersion domaine) {
        RelationHierarchiqueGeographiqueVersionEntity entity = new RelationHierarchiqueGeographiqueVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        RelationHierarchiqueGeographique s = domaine.snapshot();
        entity.setUniteParentId(s.uniteParentId().getId());
        entity.setUniteEnfantId(s.uniteEnfantId().getId());
        entity.setValiditeDebut(domaine.metadonnees().validite().debut());
        entity.setValiditeFin(domaine.metadonnees().validite().fin());
        entity.setConnaissanceDebut(domaine.metadonnees().connaissance().debut());
        entity.setConnaissanceFin(domaine.metadonnees().connaissance().fin());
        entity.setActorId(domaine.metadonnees().actorId().getId());
        entity.setReason(domaine.metadonnees().reason());
        entity.setOperation(domaine.metadonnees().operation());
        return entity;
    }

    public RelationHierarchiqueGeographiqueVersion toDomaine(RelationHierarchiqueGeographiqueVersionEntity entity) {
        RelationHierarchiqueGeographique snapshot = new RelationHierarchiqueGeographique(
                new Id(entity.getAggregateId()),
                new Id(entity.getUniteParentId()),
                new Id(entity.getUniteEnfantId()),
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin())
        );
        MetadonneesVersion metadonnees = new MetadonneesVersion(
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin()),
                new PeriodeConnaissance(entity.getConnaissanceDebut(), entity.getConnaissanceFin()),
                new Id(entity.getActorId()),
                entity.getReason(),
                entity.getOperation()
        );
        return new RelationHierarchiqueGeographiqueVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                snapshot,
                metadonnees
        );
    }
}
