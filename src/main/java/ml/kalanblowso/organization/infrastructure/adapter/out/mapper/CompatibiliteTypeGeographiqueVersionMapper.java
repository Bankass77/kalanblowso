package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.CompatibiliteTypeGeographique;
import ml.kalanblowso.organization.domain.model.CompatibiliteTypeGeographiqueVersion;
import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.CompatibiliteTypeGeographiqueVersionEntity;
import org.springframework.stereotype.Component;

@Component
public class CompatibiliteTypeGeographiqueVersionMapper {

    public CompatibiliteTypeGeographiqueVersionEntity toEntity(CompatibiliteTypeGeographiqueVersion domaine) {
        CompatibiliteTypeGeographiqueVersionEntity entity = new CompatibiliteTypeGeographiqueVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        CompatibiliteTypeGeographique s = domaine.snapshot();
        entity.setTypeParentId(s.typeParentId().getId());
        entity.setTypeEnfantId(s.typeEnfantId().getId());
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

    public CompatibiliteTypeGeographiqueVersion toDomaine(CompatibiliteTypeGeographiqueVersionEntity entity) {
        CompatibiliteTypeGeographique snapshot = new CompatibiliteTypeGeographique(
                new Id(entity.getAggregateId()),
                new Id(entity.getTypeParentId()),
                new Id(entity.getTypeEnfantId()),
                entity.getStatut()
        );
        MetadonneesVersion metadonnees = new MetadonneesVersion(
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin()),
                new PeriodeConnaissance(entity.getConnaissanceDebut(), entity.getConnaissanceFin()),
                new Id(entity.getActorId()),
                entity.getReason(),
                entity.getOperation()
        );
        return new CompatibiliteTypeGeographiqueVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                snapshot,
                metadonnees
        );
    }
}
