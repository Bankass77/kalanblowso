package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.CompatibiliteTypeGeographique;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.CompatibiliteTypeGeographiqueEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre CompatibiliteTypeGeographiqueEntity (JPA) et CompatibiliteTypeGeographique (domaine).
 */
@Component
public class CompatibiliteTypeGeographiqueMapper {

    public CompatibiliteTypeGeographiqueEntity toEntity(CompatibiliteTypeGeographique domaine) {
        return new CompatibiliteTypeGeographiqueEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.typeParentId().getId(),
                domaine.typeEnfantId().getId(),
                domaine.statut()
        );
    }

    public CompatibiliteTypeGeographique toDomaine(CompatibiliteTypeGeographiqueEntity entity) {
        return new CompatibiliteTypeGeographique(
                new Id(entity.getId()),
                new Id(entity.getTypeParentId()),
                new Id(entity.getTypeEnfantId()),
                entity.getStatut()
        );
    }
}
