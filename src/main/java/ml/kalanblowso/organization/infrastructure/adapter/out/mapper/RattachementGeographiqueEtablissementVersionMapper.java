package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.RattachementGeographiqueEtablissement;
import ml.kalanblowso.organization.domain.model.RattachementGeographiqueEtablissementVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementGeographiqueEtablissementVersionEntity;
import org.springframework.stereotype.Component;

@Component
public class RattachementGeographiqueEtablissementVersionMapper {

    public RattachementGeographiqueEtablissementVersionEntity toEntity(RattachementGeographiqueEtablissementVersion domaine) {
        RattachementGeographiqueEtablissementVersionEntity entity = new RattachementGeographiqueEtablissementVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        RattachementGeographiqueEtablissement s = domaine.snapshot();
        entity.setEtablissementId(s.etablissementId().getId());
        entity.setCommuneId(s.communeId().getId());
        entity.setValiditeDebut(domaine.metadonnees().validite().debut());
        entity.setValiditeFin(domaine.metadonnees().validite().fin());
        entity.setConnaissanceDebut(domaine.metadonnees().connaissance().debut());
        entity.setConnaissanceFin(domaine.metadonnees().connaissance().fin());
        entity.setActorId(domaine.metadonnees().actorId().getId());
        entity.setReason(domaine.metadonnees().reason());
        entity.setOperation(domaine.metadonnees().operation());
        return entity;
    }

    public RattachementGeographiqueEtablissementVersion toDomaine(RattachementGeographiqueEtablissementVersionEntity entity) {
        RattachementGeographiqueEtablissement snapshot = new RattachementGeographiqueEtablissement(
                new Id(entity.getAggregateId()),
                new Id(entity.getEtablissementId()),
                new Id(entity.getCommuneId()),
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin())
        );
        MetadonneesVersion metadonnees = new MetadonneesVersion(
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin()),
                new PeriodeConnaissance(entity.getConnaissanceDebut(), entity.getConnaissanceFin()),
                new Id(entity.getActorId()),
                entity.getReason(),
                entity.getOperation()
        );
        return new RattachementGeographiqueEtablissementVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                snapshot,
                metadonnees
        );
    }
}
