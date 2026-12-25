package ml.kalanblowso.assessment.application.port.output;

import ml.kalanblowso.assessment.domain.model.Grade;
import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.domain.vo.GradeId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GradeRepository {
    Optional<Grade> findById(GradeId id);
    boolean existsById(GradeId id);
    void save(Grade grade);
    List<Grade> findByEvaluationId(EvaluationId evaluationId);
    List<Grade> findByLearnerId(UUID learnerId);
}
