package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.TypeEtablissementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite TypeEtablissementEntity.
 */
@Repository
public interface TypeEtablissementJpaRepository extends JpaRepository<TypeEtablissementEntity, UUID> {

    Optional<TypeEtablissementEntity> findByCode(String code);
}
