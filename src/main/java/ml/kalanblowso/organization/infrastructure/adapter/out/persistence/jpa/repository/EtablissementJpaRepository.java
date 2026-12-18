package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.EtablissementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite EtablissementEntity.
 */
@Repository
public interface EtablissementJpaRepository extends JpaRepository<EtablissementEntity, UUID> {

    Optional<EtablissementEntity> findByCode(String code);
}
