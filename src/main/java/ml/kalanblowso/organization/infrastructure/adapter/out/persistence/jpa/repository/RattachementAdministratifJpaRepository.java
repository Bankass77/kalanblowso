package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementAdministratifEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite RattachementAdministratifEntity.
 */
@Repository
public interface RattachementAdministratifJpaRepository extends JpaRepository<RattachementAdministratifEntity, UUID> {

    List<RattachementAdministratifEntity> findByEtablissementId(UUID etablissementId);

    List<RattachementAdministratifEntity> findByStructureAdministrativeId(UUID structureAdministrativeId);

    Optional<RattachementAdministratifEntity> findById(UUID id);
}
