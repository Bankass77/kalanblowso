package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.TypeStructureAdministrative;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.TypeStructureAdministrativeEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre TypeStructureAdministrativeEntity (JPA) et TypeStructureAdministrative (domaine).
 */
@Component
public class TypeStructureAdministrativeMapper {

    public TypeStructureAdministrativeEntity toEntity(TypeStructureAdministrative domaine) {
        return new TypeStructureAdministrativeEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.code(),
                domaine.libelle(),
                domaine.description(),
                domaine.statut()
        );
    }

    public TypeStructureAdministrative toDomaine(TypeStructureAdministrativeEntity entity) {
        return new TypeStructureAdministrative(
                new Id(entity.getId()),
                entity.getCode(),
                entity.getLibelle(),
                entity.getDescription(),
                entity.getStatut()
        );
    }
}
