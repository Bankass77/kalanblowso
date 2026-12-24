package ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.assessment.domain.model.GradeStatus;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "report_card_detail")
public class ReportCardDetailJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "grade_id", columnDefinition = "UUID", nullable = false)
    private UUID gradeId;

    @Column(name = "evaluation_id", columnDefinition = "UUID", nullable = false)
    private UUID evaluationId;

    @Column(name = "subject_name", nullable = false)
    private String subjectName;

    @Column(name = "\"value\"")
    private Integer value;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private GradeStatus status;

    public ReportCardDetailJpaEntity() {}

    public ReportCardDetailJpaEntity(UUID id, UUID gradeId, UUID evaluationId, String subjectName, Integer value, GradeStatus status) {
        this.id = id;
        this.gradeId = gradeId;
        this.evaluationId = evaluationId;
        this.subjectName = subjectName;
        this.value = value;
        this.status = status;
    }
}
