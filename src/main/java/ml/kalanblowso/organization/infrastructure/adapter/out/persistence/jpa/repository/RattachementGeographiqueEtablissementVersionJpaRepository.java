package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementGeographiqueEtablissementVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface RattachementGeographiqueEtablissementVersionJpaRepository extends JpaRepository<RattachementGeographiqueEtablissementVersionEntity, UUID> {

    List<RattachementGeographiqueEtablissementVersionEntity> findByAggregateId(UUID aggregateId);
}
