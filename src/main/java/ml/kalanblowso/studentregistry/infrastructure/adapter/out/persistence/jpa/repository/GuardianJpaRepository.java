package ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.GuardianEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GuardianJpaRepository extends JpaRepository<GuardianEntity, UUID> {
    Optional<GuardianEntity> findByNomAndPrenoms(String nom, String prenoms);
    Optional<GuardianEntity> findByPersonRefTypeAndPersonRefId(String personRefType, UUID personRefId);
}
