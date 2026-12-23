package ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.progression.domain.model.ProgressionCampaign;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "progression_campaign")
public class ProgressionCampaignJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "period_id", nullable = false)
    private String periodId;

    @Column(name = "establishment_id", nullable = false)
    private String establishmentId;

    public ProgressionCampaignJpaEntity() {}

    public ProgressionCampaignJpaEntity(UUID id, String periodId, String establishmentId) {
        this.id = id;
        this.periodId = periodId;
        this.establishmentId = establishmentId;
    }

    public ProgressionCampaign toDomaine() {
        return new ProgressionCampaign(id, periodId, establishmentId);
    }
}
