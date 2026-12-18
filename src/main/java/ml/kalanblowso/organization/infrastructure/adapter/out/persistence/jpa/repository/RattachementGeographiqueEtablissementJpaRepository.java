package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.RattachementGeographiqueEtablissementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite RattachementGeographiqueEtablissementEntity.
 */
@Repository
public interface RattachementGeographiqueEtablissementJpaRepository extends JpaRepository<RattachementGeographiqueEtablissementEntity, UUID> {

    List<RattachementGeographiqueEtablissementEntity> findByEtablissementId(UUID etablissementId);

    List<RattachementGeographiqueEtablissementEntity> findByCommuneId(UUID communeId);

    Optional<RattachementGeographiqueEtablissementEntity> findById(UUID id);
}
