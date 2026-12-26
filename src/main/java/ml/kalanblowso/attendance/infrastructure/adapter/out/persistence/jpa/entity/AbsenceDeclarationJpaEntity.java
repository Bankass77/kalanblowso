package ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "absence_declaration")
public class AbsenceDeclarationJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "learner_id", columnDefinition = "UUID", nullable = false)
    private UUID learnerId;

    @Column(name = "enrollment_id", columnDefinition = "UUID", nullable = false)
    private UUID enrollmentId;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "absence_date", nullable = false)
    private LocalDate absenceDate;

    public AbsenceDeclarationJpaEntity() {
    }

    public AbsenceDeclarationJpaEntity(UUID id, UUID learnerId, UUID enrollmentId, String status, LocalDate absenceDate) {
        this.id = id;
        this.learnerId = learnerId;
        this.enrollmentId = enrollmentId;
        this.status = status;
        this.absenceDate = absenceDate;
    }
}
