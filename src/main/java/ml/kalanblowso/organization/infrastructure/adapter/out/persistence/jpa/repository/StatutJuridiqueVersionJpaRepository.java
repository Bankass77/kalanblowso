package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.StatutJuridiqueVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite StatutJuridiqueVersionEntity.
 */
@Repository
public interface StatutJuridiqueVersionJpaRepository extends JpaRepository<StatutJuridiqueVersionEntity, UUID> {

    List<StatutJuridiqueVersionEntity> findByAggregateId(UUID aggregateId);

    Optional<StatutJuridiqueVersionEntity> findById(UUID id);
}
