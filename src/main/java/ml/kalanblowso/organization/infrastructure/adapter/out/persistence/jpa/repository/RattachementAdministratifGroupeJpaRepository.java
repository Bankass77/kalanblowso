package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementAdministratifGroupeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite RattachementAdministratifGroupeEntity.
 */
@Repository
public interface RattachementAdministratifGroupeJpaRepository extends JpaRepository<RattachementAdministratifGroupeEntity, UUID> {

    List<RattachementAdministratifGroupeEntity> findByGroupeScolaireId(UUID groupeScolaireId);

    List<RattachementAdministratifGroupeEntity> findByStructureAdministrativeId(UUID structureAdministrativeId);

    Optional<RattachementAdministratifGroupeEntity> findById(UUID id);
}
