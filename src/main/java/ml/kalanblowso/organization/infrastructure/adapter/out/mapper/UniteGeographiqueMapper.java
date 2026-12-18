package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.UniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.UniteGeographiqueEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper entre UniteGeographiqueEntity (JPA) et UniteGeographique (domaine).
 */
@Component
public class UniteGeographiqueMapper {

    public UniteGeographiqueEntity toEntity(UniteGeographique domaine) {
        return new UniteGeographiqueEntity(
                domaine.id() != null ? domaine.id().getId() : null,
                domaine.code(),
                domaine.nom(),
                domaine.typeUniteGeographiqueId().getId(),
                domaine.statut()
        );
    }

    public UniteGeographique toDomaine(UniteGeographiqueEntity entity) {
        return new UniteGeographique(
                new Id(entity.getId()),
                entity.getCode(),
                entity.getNom(),
                new Id(entity.getTypeUniteGeographiqueId()),
                entity.getStatut()
        );
    }
}
