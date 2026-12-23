package ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.entity.EvaluationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EvaluationJpaRepository extends JpaRepository<EvaluationJpaEntity, UUID> {
}
