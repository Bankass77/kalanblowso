package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.RattachementAdministratif;
import ml.kalanblowso.organization.domain.model.RattachementAdministratifVersion;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementAdministratifVersionEntity;
import org.springframework.stereotype.Component;

@Component
public class RattachementAdministratifVersionMapper {

    public RattachementAdministratifVersionEntity toEntity(RattachementAdministratifVersion domaine) {
        RattachementAdministratifVersionEntity entity = new RattachementAdministratifVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        RattachementAdministratif s = domaine.snapshot();
        entity.setEtablissementId(s.etablissementId().getId());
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

    public RattachementAdministratifVersion toDomaine(RattachementAdministratifVersionEntity entity) {
        RattachementAdministratif snapshot = new RattachementAdministratif(
                new Id(entity.getAggregateId()),
                new Id(entity.getEtablissementId()),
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
        return new RattachementAdministratifVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                snapshot,
                metadonnees
        );
    }
}
