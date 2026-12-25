package ml.kalanblowso.assessment.infrastructure.adapter.out;

import ml.kalanblowso.assessment.application.port.output.GradeRepository;
import ml.kalanblowso.assessment.domain.model.Grade;
import ml.kalanblowso.assessment.domain.model.GradingScale;
import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.domain.vo.GradeId;
import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.entity.GradeJpaEntity;
import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.repository.GradeJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class GradeRepositoryAdapter implements GradeRepository {

    private final GradeJpaRepository gradeJpaRepository;

    public GradeRepositoryAdapter(GradeJpaRepository gradeJpaRepository) {
        this.gradeJpaRepository = gradeJpaRepository;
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
                new GradingScale(
                        UUID.randomUUID(),
                        entity.getScaleMin(),
                        entity.getScaleMax()
                )
        );
    }
}
