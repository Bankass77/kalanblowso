package ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.progression.domain.model.ProgressionDecision;
import ml.kalanblowso.progression.domain.model.ProgressionDecisionStatus;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "progression_decision")
public class ProgressionDecisionJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "class_council_id", columnDefinition = "UUID", nullable = false)
    private UUID classCouncilId;

    @Column(name = "learner_id", nullable = false)
    private String learnerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ProgressionDecisionStatus status;

    public ProgressionDecisionJpaEntity() {}

    public ProgressionDecisionJpaEntity(UUID id, UUID classCouncilId, String learnerId, ProgressionDecisionStatus status) {
        this.id = id;
        this.classCouncilId = classCouncilId;
        this.learnerId = learnerId;
        this.status = status;
    }

    public ProgressionDecision toDomaine() {
        return new ProgressionDecision(id, classCouncilId, learnerId, status);
    }
}
