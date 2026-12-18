package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.RattachementAdministratifGroupe;
import ml.kalanblowso.organization.domain.model.RattachementAdministratifGroupeVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementAdministratifGroupeVersionEntity;
import org.springframework.stereotype.Component;

@Component
public class RattachementAdministratifGroupeVersionMapper {

    public RattachementAdministratifGroupeVersionEntity toEntity(RattachementAdministratifGroupeVersion domaine) {
        RattachementAdministratifGroupeVersionEntity entity = new RattachementAdministratifGroupeVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        RattachementAdministratifGroupe s = domaine.snapshot();
        entity.setGroupeScolaireId(s.groupeScolaireId().getId());
        entity.setStructureAdministrativeId(s.structureAdministrativeId().getId());
        entity.setValiditeDebut(domaine.metadonnees().validite().debut());
        entity.setValiditeFin(domaine.metadonnees().validite().fin());
        entity.setConnaissanceDebut(domaine.metadonnees().connaissance().debut());
        entity.setConnaissanceFin(domaine.metadonnees().connaissance().fin());
        entity.setActorId(domaine.metadonnees().actorId().getId());
        entity.setReason(domaine.metadonnees().reason());
        entity.setOperation(domaine.metadonnees().operation());
        return entity;
    }

    public RattachementAdministratifGroupeVersion toDomaine(RattachementAdministratifGroupeVersionEntity entity) {
        RattachementAdministratifGroupe snapshot = new RattachementAdministratifGroupe(
                new Id(entity.getAggregateId()),
                new Id(entity.getGroupeScolaireId()),
                new Id(entity.getStructureAdministrativeId()),
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin())
        );
        MetadonneesVersion metadonnees = new MetadonneesVersion(
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin()),
                new PeriodeConnaissance(entity.getConnaissanceDebut(), entity.getConnaissanceFin()),
                new Id(entity.getActorId()),
                entity.getReason(),
                entity.getOperation()
        );
        return new RattachementAdministratifGroupeVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                snapshot,
                metadonnees
        );
    }
}
