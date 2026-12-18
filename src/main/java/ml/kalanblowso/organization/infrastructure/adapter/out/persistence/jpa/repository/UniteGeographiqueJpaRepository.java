package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.UniteGeographiqueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite UniteGeographiqueEntity.
 */
@Repository
public interface UniteGeographiqueJpaRepository extends JpaRepository<UniteGeographiqueEntity, UUID> {

    Optional<UniteGeographiqueEntity> findByCode(String code);

    List<UniteGeographiqueEntity> findByTypeUniteGeographiqueId(UUID typeUniteGeographiqueId);
}
