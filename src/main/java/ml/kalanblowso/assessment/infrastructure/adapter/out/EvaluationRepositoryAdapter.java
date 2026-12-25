package ml.kalanblowso.assessment.infrastructure.adapter.out;

import ml.kalanblowso.assessment.application.port.output.EvaluationRepository;
import ml.kalanblowso.assessment.domain.model.Evaluation;
import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.entity.EvaluationJpaEntity;
import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.repository.EvaluationJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class EvaluationRepositoryAdapter implements EvaluationRepository {

    private final EvaluationJpaRepository evaluationJpaRepository;

    public EvaluationRepositoryAdapter(EvaluationJpaRepository evaluationJpaRepository) {
        this.evaluationJpaRepository = evaluationJpaRepository;
    }

    @Override
    public Optional<Evaluation> findById(EvaluationId id) {
        return evaluationJpaRepository.findById(id.getId()).map(EvaluationJpaEntity::toDomaine);
    }

    @Override
    public boolean existsById(EvaluationId id) {
        return evaluationJpaRepository.existsById(id.getId());
    }

    @Override
    public void save(Evaluation evaluation) {
        evaluationJpaRepository.save(new EvaluationJpaEntity(
                evaluation.id().getId(),
                evaluation.classId(),
                evaluation.subjectId(),
                evaluation.periodId()
        ));
    }
}
