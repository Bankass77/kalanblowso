package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementGroupeVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface RattachementGroupeVersionJpaRepository extends JpaRepository<RattachementGroupeVersionEntity, UUID> {

    List<RattachementGroupeVersionEntity> findByAggregateId(UUID aggregateId);
}
