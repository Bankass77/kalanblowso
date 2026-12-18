package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.RelationHierarchiqueGeographique;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RelationHierarchiqueGeographiqueEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre RelationHierarchiqueGeographiqueEntity (JPA) et RelationHierarchiqueGeographique (domaine).
 */
@Component
public class RelationHierarchiqueGeographiqueMapper {

    public RelationHierarchiqueGeographiqueEntity toEntity(RelationHierarchiqueGeographique domaine) {
        return new RelationHierarchiqueGeographiqueEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.uniteParentId().getId(),
                domaine.uniteEnfantId().getId(),
                domaine.validite().debut(),
                domaine.validite().fin()
        );
    }

    public RelationHierarchiqueGeographique toDomaine(RelationHierarchiqueGeographiqueEntity entity) {
        return new RelationHierarchiqueGeographique(
                new Id(entity.getId()),
                new Id(entity.getUniteParentId()),
                new Id(entity.getUniteEnfantId()),
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin())
        );
    }
}
