package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.Etablissement;
import ml.kalanblowso.organization.domain.model.EtablissementVersion;
import ml.kalanblowso.organization.domain.model.MetadonneesVersion;
import ml.kalanblowso.organization.domain.model.PeriodeConnaissance;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.EtablissementVersionEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre {@link EtablissementVersionEntity} (JPA) et {@link EtablissementVersion} (domaine).
 */
@Component
public class EtablissementVersionMapper {

    public EtablissementVersionEntity toEntity(EtablissementVersion domaine) {
        EtablissementVersionEntity entity = new EtablissementVersionEntity();
        entity.setId(domaine.id().getId());
        entity.setAggregateId(domaine.aggregateId().getId());
        Etablissement s = domaine.snapshot();
        entity.setCode(s.code());
        entity.setNomOfficiel(s.nomOfficiel());
        entity.setNomUsuel(s.nomUsuel());
        entity.setAdresse(s.adresse());
        entity.setLatitude(s.latitude());
        entity.setLongitude(s.longitude());
        entity.setTypeEtablissementId(s.typeEtablissementId().getId());
        entity.setStatutJuridiqueId(s.statutJuridiqueId().getId());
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

    public EtablissementVersion toDomaine(EtablissementVersionEntity entity) {
        Etablissement snapshot = new Etablissement(
                new Id(entity.getAggregateId()),
                entity.getCode(),
                entity.getNomOfficiel(),
                entity.getNomUsuel(),
                entity.getAdresse(),
                entity.getLatitude(),
                entity.getLongitude(),
                new Id(entity.getTypeEtablissementId()),
                new Id(entity.getStatutJuridiqueId()),
                entity.getStatut()
        );
        MetadonneesVersion metadonnees = new MetadonneesVersion(
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin()),
                new PeriodeConnaissance(entity.getConnaissanceDebut(), entity.getConnaissanceFin()),
                new Id(entity.getActorId()),
                entity.getReason(),
                entity.getOperation()
        );
        return new EtablissementVersion(
                new Id(entity.getId()),
                new Id(entity.getAggregateId()),
                snapshot,
                metadonnees
        );
    }
}
