package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementAdministratifGroupeVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface RattachementAdministratifGroupeVersionJpaRepository extends JpaRepository<RattachementAdministratifGroupeVersionEntity, UUID> {

    List<RattachementAdministratifGroupeVersionEntity> findByAggregateId(UUID aggregateId);
}
