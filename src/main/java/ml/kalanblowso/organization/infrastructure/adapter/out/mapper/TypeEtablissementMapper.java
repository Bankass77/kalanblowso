package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.TypeEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.TypeEtablissementEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre TypeEtablissementEntity (JPA) et TypeEtablissement (domaine).
 */
@Component
public class TypeEtablissementMapper {

    public TypeEtablissementEntity toEntity(TypeEtablissement domaine) {
        return new TypeEtablissementEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.code(),
                domaine.libelle(),
                domaine.description(),
                domaine.statut()
        );
    }

    public TypeEtablissement toDomaine(TypeEtablissementEntity entity) {
        return new TypeEtablissement(
                new Id(entity.getId()),
                entity.getCode(),
                entity.getLibelle(),
                entity.getDescription(),
                entity.getStatut()
        );
    }
}
