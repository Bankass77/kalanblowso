package ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.assessment.domain.model.Grade;
import ml.kalanblowso.assessment.domain.model.GradeStatus;
import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.domain.vo.GradeId;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "grade")
public class GradeJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "evaluation_id", columnDefinition = "UUID", nullable = false)
    private UUID evaluationId;

    @Column(name = "learner_id", columnDefinition = "UUID", nullable = false)
    private UUID learnerId;

    @Column(name = "\"value\"")
    private Integer value;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private GradeStatus status;

    @Column(name = "scale_min", nullable = false)
    private Integer scaleMin;

    @Column(name = "scale_max", nullable = false)
    private Integer scaleMax;

    public GradeJpaEntity() {}

    public GradeJpaEntity(UUID id, UUID evaluationId, UUID learnerId, Integer value, GradeStatus status, Integer scaleMin, Integer scaleMax) {
        this.id = id;
        this.evaluationId = evaluationId;
        this.learnerId = learnerId;
        this.value = value;
        this.status = status;
        this.scaleMin = scaleMin;
        this.scaleMax = scaleMax;
    }

    public Grade toDomaine() {
        return new Grade(
                new GradeId(id),
                new EvaluationId(evaluationId),
                learnerId,
                value,
                status,
                new ml.kalanblowso.assessment.domain.model.GradingScale(UUID.randomUUID(), scaleMin, scaleMax)
        );
    }
}
