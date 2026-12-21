package ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.PersonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GuardianJpaRepository extends JpaRepository<PersonEntity, UUID> {
    Optional<PersonEntity> findByNomAndPrenoms(String nom, String prenoms);
}
