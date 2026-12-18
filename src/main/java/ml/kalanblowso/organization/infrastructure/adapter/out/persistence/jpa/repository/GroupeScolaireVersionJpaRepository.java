package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.GroupeScolaireVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite GroupeScolaireVersionEntity.
 */
@Repository
public interface GroupeScolaireVersionJpaRepository extends JpaRepository<GroupeScolaireVersionEntity, UUID> {

    List<GroupeScolaireVersionEntity> findByAggregateId(UUID aggregateId);

    Optional<GroupeScolaireVersionEntity> findById(UUID id);
}
