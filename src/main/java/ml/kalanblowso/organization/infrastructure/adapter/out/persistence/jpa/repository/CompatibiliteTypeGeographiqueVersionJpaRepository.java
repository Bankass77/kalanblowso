package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.CompatibiliteTypeGeographiqueVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface CompatibiliteTypeGeographiqueVersionJpaRepository extends JpaRepository<CompatibiliteTypeGeographiqueVersionEntity, UUID> {

    List<CompatibiliteTypeGeographiqueVersionEntity> findByAggregateId(UUID aggregateId);
}
