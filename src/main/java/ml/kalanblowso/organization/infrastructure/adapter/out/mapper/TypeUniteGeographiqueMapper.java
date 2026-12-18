package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.TypeUniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.TypeUniteGeographiqueEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre TypeUniteGeographiqueEntity (JPA) et TypeUniteGeographique (domaine).
 */
@Component
public class TypeUniteGeographiqueMapper {

    public TypeUniteGeographiqueEntity toEntity(TypeUniteGeographique domaine) {
        return new TypeUniteGeographiqueEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.code(),
                domaine.libelle(),
                domaine.description(),
                domaine.statut()
        );
    }

    public TypeUniteGeographique toDomaine(TypeUniteGeographiqueEntity entity) {
        return new TypeUniteGeographique(
                new Id(entity.getId()),
                entity.getCode(),
                entity.getLibelle(),
                entity.getDescription(),
                entity.getStatut()
        );
    }
}
