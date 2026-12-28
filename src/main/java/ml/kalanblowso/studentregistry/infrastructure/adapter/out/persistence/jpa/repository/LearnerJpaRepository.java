package ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.studentregistry.infrastructure.adapter.out.persistence.jpa.entity.LearnerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface LearnerJpaRepository extends JpaRepository<LearnerEntity, UUID> {
    Optional<LearnerEntity> findByMatricule(String matricule);
    Optional<LearnerEntity> findByPersonneId(UUID personneId);
}
