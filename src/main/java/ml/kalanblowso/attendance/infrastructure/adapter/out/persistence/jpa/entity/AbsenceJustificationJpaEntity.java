package ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.attendance.domain.model.AbsenceJustification;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "absence_justification")
public class AbsenceJustificationJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "attendance_record_id", columnDefinition = "UUID", nullable = false)
    private UUID attendanceRecordId;

    @Column(name = "document")
    private String document;

    @Column(name = "decision")
    private String decision;

    public AbsenceJustificationJpaEntity() {}

    public AbsenceJustificationJpaEntity(UUID id, UUID attendanceRecordId, String document, String decision) {
        this.id = id;
        this.attendanceRecordId = attendanceRecordId;
        this.document = document;
        this.decision = decision;
    }

    public AbsenceJustification toDomaine() {
        return new AbsenceJustification(
                id, attendanceRecordId, document, decision
        );
    }
}
