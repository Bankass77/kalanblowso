package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.EtablissementVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite EtablissementVersionEntity.
 */
@Repository
public interface EtablissementVersionJpaRepository extends JpaRepository<EtablissementVersionEntity, UUID> {

    List<EtablissementVersionEntity> findByAggregateId(UUID aggregateId);

    Optional<EtablissementVersionEntity> findById(UUID id);
}
