package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.GroupeScolaire;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.GroupeScolaireEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre GroupeScolaireEntity (JPA) et GroupeScolaire (domaine).
 */
@Component
public class GroupeScolaireMapper {

    public GroupeScolaireEntity toEntity(GroupeScolaire domaine) {
        return new GroupeScolaireEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.code(),
                domaine.nomOfficiel(),
                domaine.nomUsuel(),
                domaine.statut()
        );
    }

    public GroupeScolaire toDomaine(GroupeScolaireEntity entity) {
        return new GroupeScolaire(
                new Id(entity.getId()),
                entity.getCode(),
                entity.getNomOfficiel(),
                entity.getNomUsuel(),
                entity.getStatut()
        );
    }
}
