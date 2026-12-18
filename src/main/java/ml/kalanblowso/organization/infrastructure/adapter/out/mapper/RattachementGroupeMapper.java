package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.RattachementGroupe;
import ml.kalanblowso.organization.domain.model.PeriodeValidite;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementGroupeEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre RattachementGroupeEntity (JPA) et RattachementGroupe (domaine).
 */
@Component
public class RattachementGroupeMapper {

    public RattachementGroupeEntity toEntity(RattachementGroupe domaine) {
        return new RattachementGroupeEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.etablissementId().getId(),
                domaine.groupeScolaireId().getId(),
                domaine.validite().debut(),
                domaine.validite().fin()
        );
    }

    public RattachementGroupe toDomaine(RattachementGroupeEntity entity) {
        return new RattachementGroupe(
                new Id(entity.getId()),
                new Id(entity.getEtablissementId()),
                new Id(entity.getGroupeScolaireId()),
                new PeriodeValidite(entity.getValiditeDebut(), entity.getValiditeFin())
        );
    }
}
