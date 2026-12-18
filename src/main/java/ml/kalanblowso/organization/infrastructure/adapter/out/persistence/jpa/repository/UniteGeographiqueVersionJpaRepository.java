package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.UniteGeographiqueVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite UniteGeographiqueVersionEntity.
 */
@Repository
public interface UniteGeographiqueVersionJpaRepository extends JpaRepository<UniteGeographiqueVersionEntity, UUID> {

    List<UniteGeographiqueVersionEntity> findByAggregateId(UUID aggregateId);

    Optional<UniteGeographiqueVersionEntity> findById(UUID id);
}
