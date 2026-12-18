package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.model.UniteGeographique;
import ml.kalanblowso.organization.domain.model.UniteGeographiqueVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.UniteGeographiqueVersionEntity;
import org.springframework.stereotype.Component;

@Component
public class UniteGeographiqueVersionMapper {

    public UniteGeographiqueVersionEntity toEntity(UniteGeographiqueVersion domaine) {
        UniteGeographiqueVersionEntity entity = new UniteGeographiqueVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        UniteGeographique s = domaine.snapshot();
        entity.setCode(s.code());
        entity.setNom(s.nom());
        entity.setTypeUniteGeographiqueId(s.typeUniteGeographiqueId().getId());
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

    public UniteGeographiqueVersion toDomaine(UniteGeographiqueVersionEntity entity) {
        UniteGeographique snapshot = new UniteGeographique(
                new Id(entity.getAggregateId()),
                entity.getCode(),
                entity.getNom(),
                new Id(entity.getTypeUniteGeographiqueId()),
                entity.getStatut()
        );
        MetadonneesVersion metadonnees = new MetadonneesVersion(
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin()),
                new PeriodeConnaissance(entity.getConnaissanceDebut(), entity.getConnaissanceFin()),
                new Id(entity.getActorId()),
                entity.getReason(),
                entity.getOperation()
        );
        return new UniteGeographiqueVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                snapshot,
                metadonnees
        );
    }
}
