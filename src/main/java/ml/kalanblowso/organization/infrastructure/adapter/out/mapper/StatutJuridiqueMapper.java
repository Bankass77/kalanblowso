package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.StatutJuridique;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.StatutJuridiqueEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre StatutJuridiqueEntity (JPA) et StatutJuridique (domaine).
 */
@Component
public class StatutJuridiqueMapper {

    public StatutJuridiqueEntity toEntity(StatutJuridique domaine) {
        return new StatutJuridiqueEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.code(),
                domaine.libelle(),
                domaine.description(),
                domaine.statut()
        );
    }

    public StatutJuridique toDomaine(StatutJuridiqueEntity entity) {
        return new StatutJuridique(
                new Id(entity.getId()),
                entity.getCode(),
                entity.getLibelle(),
                entity.getDescription(),
                entity.getStatut()
        );
    }
}
