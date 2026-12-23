package ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.progression.domain.model.ClassCouncil;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "class_council")
public class ClassCouncilJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "class_id", nullable = false)
    private String classId;

    @Column(name = "period_id", nullable = false)
    private String periodId;

    public ClassCouncilJpaEntity() {}

    public ClassCouncilJpaEntity(UUID id, String classId, String periodId) {
        this.id = id;
        this.classId = classId;
        this.periodId = periodId;
    }

    public ClassCouncil toDomaine() {
        return new ClassCouncil(id, classId, periodId);
    }
}
