package ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.entity.ProgressionDecisionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProgressionDecisionJpaRepository extends JpaRepository<ProgressionDecisionJpaEntity, UUID> {
    List<ProgressionDecisionJpaEntity> findByClassCouncilId(UUID classCouncilId);
}
