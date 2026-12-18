package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.StructureAdministrativeVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite StructureAdministrativeVersionEntity.
 */
@Repository
public interface StructureAdministrativeVersionJpaRepository extends JpaRepository<StructureAdministrativeVersionEntity, UUID> {

    List<StructureAdministrativeVersionEntity> findByAggregateId(UUID aggregateId);

    Optional<StructureAdministrativeVersionEntity> findById(UUID id);
}
