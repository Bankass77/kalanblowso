package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.StatutJuridiqueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite StatutJuridiqueEntity.
 */
@Repository
public interface StatutJuridiqueJpaRepository extends JpaRepository<StatutJuridiqueEntity, UUID> {

    Optional<StatutJuridiqueEntity> findByCode(String code);
}
