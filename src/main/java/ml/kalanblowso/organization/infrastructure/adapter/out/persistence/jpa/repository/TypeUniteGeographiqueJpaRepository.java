package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.TypeUniteGeographiqueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository Spring Data pour l'entite TypeUniteGeographiqueEntity.
 */
@Repository
public interface TypeUniteGeographiqueJpaRepository extends JpaRepository<TypeUniteGeographiqueEntity, UUID> {

    Optional<TypeUniteGeographiqueEntity> findByCode(String code);
}
