package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementGroupeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite RattachementGroupeEntity.
 */
@Repository
public interface RattachementGroupeJpaRepository extends JpaRepository<RattachementGroupeEntity, UUID> {

    List<RattachementGroupeEntity> findByEtablissementId(UUID etablissementId);

    List<RattachementGroupeEntity> findByGroupeScolaireId(UUID groupeScolaireId);

    Optional<RattachementGroupeEntity> findById(UUID id);
}
