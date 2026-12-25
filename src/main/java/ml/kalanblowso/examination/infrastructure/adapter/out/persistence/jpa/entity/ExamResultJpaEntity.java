package ml.kalanblowso.examination.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.examination.domain.model.ExamResult;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "exam_result")
public class ExamResultJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "campaign_id", columnDefinition = "UUID", nullable = false)
    private UUID campaignId;

    @Column(name = "candidate_id", nullable = false)
    private String candidateId;

    @Column(name = "exam_code", nullable = false)
    private String examCode;

    @Column(name = "score", nullable = false)
    private Double score;

    public ExamResultJpaEntity() {}

    public ExamResultJpaEntity(UUID id, UUID campaignId, String candidateId, String examCode, Double score) {
        this.id = id;
        this.campaignId = campaignId;
        this.candidateId = candidateId;
        this.examCode = examCode;
        this.score = score;
    }

    public ExamResult toDomaine() {
        return new ExamResult(campaignId, candidateId, examCode, score);
    }
}
