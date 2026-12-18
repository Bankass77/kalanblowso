package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.RattachementAdministratif;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementAdministratifEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre RattachementAdministratifEntity (JPA) et RattachementAdministratif (domaine).
 */
@Component
public class RattachementAdministratifMapper {

    public RattachementAdministratifEntity toEntity(RattachementAdministratif domaine) {
        return new RattachementAdministratifEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.etablissementId().getId(),
                domaine.structureAdministrativeId().getId(),
                domaine.validite().debut(),
                domaine.validite().fin()
        );
    }

    public RattachementAdministratif toDomaine(RattachementAdministratifEntity entity) {
        return new RattachementAdministratif(
                new Id(entity.getId()),
                new Id(entity.getEtablissementId()),
                new Id(entity.getStructureAdministrativeId()),
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin())
        );
    }
}
