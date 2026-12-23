package ml.kalanblowso.examination.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.examination.domain.model.ExamCampaign;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "exam_campaign")
public class ExamCampaignJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "period_id", nullable = false)
    private String periodId;

    public ExamCampaignJpaEntity() {}

    public ExamCampaignJpaEntity(UUID id, String name, String periodId) {
        this.id = id;
        this.name = name;
        this.periodId = periodId;
    }

    public ExamCampaign toDomaine() {
        return new ExamCampaign(id, name, periodId);
    }
}
