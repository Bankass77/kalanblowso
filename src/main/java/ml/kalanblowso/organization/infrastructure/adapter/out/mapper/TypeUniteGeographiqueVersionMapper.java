package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.model.TypeUniteGeographique;
import ml.kalanblowso.organization.domain.model.TypeUniteGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.TypeUniteGeographiqueVersionEntity;
import org.springframework.stereotype.Component;

@Component
public class TypeUniteGeographiqueVersionMapper {

    public TypeUniteGeographiqueVersionEntity toEntity(TypeUniteGeographiqueVersion domaine) {
        TypeUniteGeographiqueVersionEntity entity = new TypeUniteGeographiqueVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        TypeUniteGeographique s = domaine.snapshot();
        entity.setCode(s.code());
        entity.setLibelle(s.libelle());
        entity.setDescription(s.description());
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

    public TypeUniteGeographiqueVersion toDomaine(TypeUniteGeographiqueVersionEntity entity) {
        TypeUniteGeographique snapshot = new TypeUniteGeographique(
                new Id(entity.getAggregateId()),
                entity.getCode(),
                entity.getLibelle(),
                entity.getDescription(),
                entity.getStatut()
        );
        MetadonneesVersion metadonnees = new MetadonneesVersion(
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin()),
                new PeriodeConnaissance(entity.getConnaissanceDebut(), entity.getConnaissanceFin()),
                new Id(entity.getActorId()),
                entity.getReason(),
                entity.getOperation()
        );
        return new TypeUniteGeographiqueVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                snapshot,
                metadonnees
        );
    }
}
