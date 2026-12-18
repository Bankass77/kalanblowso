package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.TypeStructureAdministrativeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite TypeStructureAdministrativeEntity.
 */
@Repository
public interface TypeStructureAdministrativeJpaRepository extends JpaRepository<TypeStructureAdministrativeEntity, UUID> {

    Optional<TypeStructureAdministrativeEntity> findByCode(String code);
}
