package ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "teacher_absence")
public class TeacherAbsenceJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "teacher_id", columnDefinition = "UUID", nullable = false)
    private UUID teacherId;

    @Column(name = "account_id")
    private String accountId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "reason")
    private String reason;

    @Column(name = "status", nullable = false)
    private String status;

    public TeacherAbsenceJpaEntity() {}

    public TeacherAbsenceJpaEntity(UUID id, UUID teacherId, String accountId, LocalDate startDate, LocalDate endDate, String reason, String status) {
        this.id = id;
        this.teacherId = teacherId;
        this.accountId = accountId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.status = status;
    }
}
