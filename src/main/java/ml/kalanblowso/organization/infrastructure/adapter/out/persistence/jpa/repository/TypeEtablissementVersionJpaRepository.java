package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.TypeEtablissementVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite TypeEtablissementVersionEntity.
 */
@Repository
public interface TypeEtablissementVersionJpaRepository extends JpaRepository<TypeEtablissementVersionEntity, UUID> {

    List<TypeEtablissementVersionEntity> findByAggregateId(UUID aggregateId);

    Optional<TypeEtablissementVersionEntity> findById(UUID id);
}
