package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.StructureAdministrative;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.StructureAdministrativeEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre StructureAdministrativeEntity (JPA) et StructureAdministrative (domaine).
 */
@Component
public class StructureAdministrativeMapper {

    public StructureAdministrativeEntity toEntity(StructureAdministrative domaine) {
        return new StructureAdministrativeEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.code(),
                domaine.nom(),
                domaine.typeStructureAdministrativeId().getId(),
                domaine.statut()
        );
    }

    public StructureAdministrative toDomaine(StructureAdministrativeEntity entity) {
        return new StructureAdministrative(
                new Id(entity.getId()),
                entity.getCode(),
                entity.getNom(),
                new Id(entity.getTypeStructureAdministrativeId()),
                entity.getStatut()
        );
    }
}
