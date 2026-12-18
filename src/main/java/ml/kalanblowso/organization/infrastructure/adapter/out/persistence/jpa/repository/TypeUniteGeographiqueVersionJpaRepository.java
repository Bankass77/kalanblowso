package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.TypeUniteGeographiqueVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite TypeUniteGeographiqueVersionEntity.
 */
@Repository
public interface TypeUniteGeographiqueVersionJpaRepository extends JpaRepository<TypeUniteGeographiqueVersionEntity, UUID> {

    List<TypeUniteGeographiqueVersionEntity> findByAggregateId(UUID aggregateId);

    Optional<TypeUniteGeographiqueVersionEntity> findById(UUID id);
}
