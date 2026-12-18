package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.RattachementAdministratifGroupe;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementAdministratifGroupeEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre RattachementAdministratifGroupeEntity (JPA) et RattachementAdministratifGroupe (domaine).
 */
@Component
public class RattachementAdministratifGroupeMapper {

    public RattachementAdministratifGroupeEntity toEntity(RattachementAdministratifGroupe domaine) {
        return new RattachementAdministratifGroupeEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.groupeScolaireId().getId(),
                domaine.structureAdministrativeId().getId(),
                domaine.validite().debut(),
                domaine.validite().fin()
        );
    }

    public RattachementAdministratifGroupe toDomaine(RattachementAdministratifGroupeEntity entity) {
        return new RattachementAdministratifGroupe(
                new Id(entity.getId()),
                new Id(entity.getGroupeScolaireId()),
                new Id(entity.getStructureAdministrativeId()),
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin())
        );
    }
}
