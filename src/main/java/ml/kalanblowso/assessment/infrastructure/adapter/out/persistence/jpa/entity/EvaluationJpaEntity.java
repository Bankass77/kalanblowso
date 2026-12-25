package ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.assessment.domain.model.Evaluation;
import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "evaluation")
public class EvaluationJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "class_id", nullable = false)
    private String classId;

    @Column(name = "subject_id", nullable = false)
    private String subjectId;

    @Column(name = "period_id", nullable = false)
    private String periodId;

    public EvaluationJpaEntity() {}

    public EvaluationJpaEntity(UUID id, String classId, String subjectId, String periodId) {
        this.id = id;
        this.classId = classId;
        this.subjectId = subjectId;
        this.periodId = periodId;
    }

    public Evaluation toDomaine() {
        return new Evaluation(
                new EvaluationId(id),
                classId, subjectId, periodId
        );
    }
}
