package ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.entity.GradeJpaEntity;
import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.domain.vo.GradeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GradeJpaRepository extends JpaRepository<GradeJpaEntity, UUID> {
    List<GradeJpaEntity> findByEvaluationId(UUID evaluationId);
    List<GradeJpaEntity> findByLearnerId(UUID learnerId);
}
