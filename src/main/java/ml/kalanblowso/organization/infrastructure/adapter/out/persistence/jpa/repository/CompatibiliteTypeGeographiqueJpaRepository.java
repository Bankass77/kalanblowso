package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.CompatibiliteTypeGeographiqueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite CompatibiliteTypeGeographiqueEntity.
 */
@Repository
public interface CompatibiliteTypeGeographiqueJpaRepository extends JpaRepository<CompatibiliteTypeGeographiqueEntity, UUID> {

    List<CompatibiliteTypeGeographiqueEntity> findByTypeParentId(UUID typeParentId);

    List<CompatibiliteTypeGeographiqueEntity> findByTypeEnfantId(UUID typeEnfantId);
}
