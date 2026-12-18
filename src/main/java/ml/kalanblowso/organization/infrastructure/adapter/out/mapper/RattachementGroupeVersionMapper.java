package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.RattachementGroupe;
import ml.kalanblowso.organization.domain.model.RattachementGroupeVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementGroupeVersionEntity;
import org.springframework.stereotype.Component;

@Component
public class RattachementGroupeVersionMapper {

    public RattachementGroupeVersionEntity toEntity(RattachementGroupeVersion domaine) {
        RattachementGroupeVersionEntity entity = new RattachementGroupeVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        RattachementGroupe s = domaine.snapshot();
        entity.setEtablissementId(s.etablissementId().getId());
        entity.setGroupeScolaireId(s.groupeScolaireId().getId());
        entity.setValiditeDebut(domaine.metadonnees().validite().debut());
        entity.setValiditeFin(domaine.metadonnees().validite().fin());
        entity.setConnaissanceDebut(domaine.metadonnees().connaissance().debut());
        entity.setConnaissanceFin(domaine.metadonnees().connaissance().fin());
        entity.setActorId(domaine.metadonnees().actorId().getId());
        entity.setReason(domaine.metadonnees().reason());
        entity.setOperation(domaine.metadonnees().operation());
        return entity;
    }

    public RattachementGroupeVersion toDomaine(RattachementGroupeVersionEntity entity) {
        RattachementGroupe snapshot = new RattachementGroupe(
                new Id(entity.getAggregateId()),
                new Id(entity.getEtablissementId()),
                new Id(entity.getGroupeScolaireId()),
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin())
        );
        MetadonneesVersion metadonnees = new MetadonneesVersion(
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin()),
                new PeriodeConnaissance(entity.getConnaissanceDebut(), entity.getConnaissanceFin()),
                new Id(entity.getActorId()),
                entity.getReason(),
                entity.getOperation()
        );
        return new RattachementGroupeVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                snapshot,
                metadonnees
        );
    }
}
