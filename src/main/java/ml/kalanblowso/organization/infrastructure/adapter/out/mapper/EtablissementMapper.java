package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.Etablissement;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.EtablissementEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre EtablissementEntity (JPA) et Etablissement (domaine).
 */
@Component
public class EtablissementMapper {

    public EtablissementEntity toEntity(Etablissement domaine) {
        return new EtablissementEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.code(),
                domaine.nomOfficiel(),
                domaine.nomUsuel(),
                domaine.adresse(),
                domaine.latitude(),
                domaine.longitude(),
                domaine.typeEtablissementId().getId(),
                domaine.statutJuridiqueId().getId(),
                domaine.statut()
        );
    }

    public Etablissement toDomaine(EtablissementEntity entity) {
        return new Etablissement(
                new Id(entity.getId()),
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
    }
}
