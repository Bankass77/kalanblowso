package ml.kalanblowso.assessment.infrastructure.adapter.out;

import ml.kalanblowso.assessment.application.port.output.EvaluationRepository;
import ml.kalanblowso.assessment.application.port.output.GradeRepository;
import ml.kalanblowso.assessment.domain.model.Evaluation;
import ml.kalanblowso.assessment.domain.model.Grade;
import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.domain.vo.GradeId;
import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.entity.EvaluationJpaEntity;
import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.entity.GradeJpaEntity;
import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.repository.EvaluationJpaRepository;
import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.repository.GradeJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class EvaluationRepositoryAdapter implements EvaluationRepository, GradeRepository {

    private final EvaluationJpaRepository evaluationJpaRepository;
    private final GradeJpaRepository gradeJpaRepository;

    public EvaluationRepositoryAdapter(EvaluationJpaRepository evaluationJpaRepository,
                                       GradeJpaRepository gradeJpaRepository) {
        this.evaluationJpaRepository = evaluationJpaRepository;
        this.gradeJpaRepository = gradeJpaRepository;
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

    @Override
    public Optional<Grade> findById(GradeId id) {
        return gradeJpaRepository.findById(id.getId()).map(this::toDomaine);
    }

    @Override
    public boolean existsById(GradeId id) {
        return gradeJpaRepository.existsById(id.getId());
    }

    @Override
    public void save(Grade grade) {
        gradeJpaRepository.save(new GradeJpaEntity(
                grade.id().getId(),
                grade.evaluationId().getId(),
                grade.learnerId(),
                grade.value(),
                grade.status(),
                grade.scale().min(),
                grade.scale().max()
        ));
    }

    @Override
    public List<Grade> findByEvaluationId(EvaluationId evaluationId) {
        return gradeJpaRepository.findByEvaluationId(evaluationId.getId()).stream()
                .map(this::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public List<Grade> findByLearnerId(UUID learnerId) {
        return gradeJpaRepository.findByLearnerId(learnerId).stream()
                .map(this::toDomaine)
                .collect(Collectors.toList());
    }

    private Grade toDomaine(GradeJpaEntity entity) {
        return new Grade(
                new GradeId(entity.getId()),
                new EvaluationId(entity.getEvaluationId()),
                entity.getLearnerId(),
                entity.getValue(),
                entity.getStatus(),
                new ml.kalanblowso.assessment.domain.model.GradingScale(
                        UUID.randomUUID(),
                        entity.getScaleMin(),
                        entity.getScaleMax()
                )
        );
    }
}
