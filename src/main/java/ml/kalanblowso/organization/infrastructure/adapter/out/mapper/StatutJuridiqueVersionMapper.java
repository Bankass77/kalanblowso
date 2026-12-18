package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.StatutJuridique;
import ml.kalanblowso.organization.domain.model.StatutJuridiqueVersion;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.StatutJuridiqueVersionEntity;
import org.springframework.stereotype.Component;

@Component
public class StatutJuridiqueVersionMapper {

    public StatutJuridiqueVersionEntity toEntity(StatutJuridiqueVersion domaine) {
        StatutJuridiqueVersionEntity entity = new StatutJuridiqueVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        StatutJuridique s = domaine.snapshot();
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

    public StatutJuridiqueVersion toDomaine(StatutJuridiqueVersionEntity entity) {
        StatutJuridique snapshot = new StatutJuridique(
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
        return new StatutJuridiqueVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                snapshot,
                metadonnees
        );
    }
}
