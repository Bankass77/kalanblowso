package ml.kalanblowso.assessment.application.port.output;

import ml.kalanblowso.assessment.domain.model.Evaluation;
import ml.kalanblowso.assessment.domain.vo.EvaluationId;

import java.util.Optional;

public interface EvaluationRepository {
    Optional<Evaluation> findById(EvaluationId id);
    boolean existsById(EvaluationId id);
    void save(Evaluation evaluation);
}
