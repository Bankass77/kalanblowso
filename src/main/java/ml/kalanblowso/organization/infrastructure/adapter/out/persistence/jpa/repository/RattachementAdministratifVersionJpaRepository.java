package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementAdministratifVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface RattachementAdministratifVersionJpaRepository extends JpaRepository<RattachementAdministratifVersionEntity, UUID> {

    List<RattachementAdministratifVersionEntity> findByAggregateId(UUID aggregateId);
}
