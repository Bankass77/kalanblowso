package ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.assessment.domain.model.ReportCard;
import ml.kalanblowso.assessment.domain.model.ReportCardDetail;
import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.domain.vo.GradeId;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "report_card")
public class ReportCardJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "learner_id", columnDefinition = "UUID", nullable = false)
    private UUID learnerId;

    @Column(name = "period_id", nullable = false)
    private String periodId;

    @Column(name = "average")
    private Double average;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "report_card_id", nullable = false)
    private List<ReportCardDetailJpaEntity> details = new ArrayList<>();

    public ReportCardJpaEntity() {}

    public ReportCard toDomaine() {
        List<ReportCardDetail> domaineDetails = details.stream()
                .map(d -> new ReportCardDetail(
                        d.getId(),
                        new GradeId(d.getGradeId()),
                        new EvaluationId(d.getEvaluationId()),
                        d.getSubjectName(),
                        d.getValue(),
                        d.getStatus()))
                .toList();
        return new ReportCard(id, learnerId, periodId, domaineDetails, average);
    }

    public static ReportCardJpaEntity fromDomaine(ReportCard reportCard) {
        ReportCardJpaEntity entity = new ReportCardJpaEntity();
        entity.setId(reportCard.id());
        entity.setLearnerId(reportCard.learnerId());
        entity.setPeriodId(reportCard.periodId());
        entity.setAverage(reportCard.average());
        entity.setDetails(reportCard.details().stream()
                .map(d -> new ReportCardDetailJpaEntity(
                        d.id(),
                        d.gradeId().getId(),
                        d.evaluationId().getId(),
                        d.subjectName(),
                        d.value(),
                        d.status()))
                .toList());
        return entity;
    }
}
