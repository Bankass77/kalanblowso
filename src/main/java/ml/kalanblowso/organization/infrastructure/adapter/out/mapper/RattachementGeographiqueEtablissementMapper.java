package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.RattachementGeographiqueEtablissement;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementGeographiqueEtablissementEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre RattachementGeographiqueEtablissementEntity (JPA) et RattachementGeographiqueEtablissement (domaine).
 */
@Component
public class RattachementGeographiqueEtablissementMapper {

    public RattachementGeographiqueEtablissementEntity toEntity(RattachementGeographiqueEtablissement domaine) {
        return new RattachementGeographiqueEtablissementEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.etablissementId().getId(),
                domaine.communeId().getId(),
                domaine.validite().debut(),
                domaine.validite().fin()
        );
    }

    public RattachementGeographiqueEtablissement toDomaine(RattachementGeographiqueEtablissementEntity entity) {
        return new RattachementGeographiqueEtablissement(
                new Id(entity.getId()),
                new Id(entity.getEtablissementId()),
                new Id(entity.getCommuneId()),
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin())
        );
    }
}
