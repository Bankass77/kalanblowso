package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RelationHierarchiqueGeographiqueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite RelationHierarchiqueGeographiqueEntity.
 */
@Repository
public interface RelationHierarchiqueGeographiqueJpaRepository extends JpaRepository<RelationHierarchiqueGeographiqueEntity, UUID> {

    List<RelationHierarchiqueGeographiqueEntity> findByUniteParentId(UUID uniteParentId);

    List<RelationHierarchiqueGeographiqueEntity> findByUniteEnfantId(UUID uniteEnfantId);

    Optional<RelationHierarchiqueGeographiqueEntity> findById(UUID id);
}
