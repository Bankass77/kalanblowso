package ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.attendance.domain.model.AttendanceRecord;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "attendance_record")
public class AttendanceRecordJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "enrollment_id", columnDefinition = "UUID", nullable = false)
    private UUID enrollmentId;

    @Column(name = "session_id", columnDefinition = "UUID", nullable = false)
    private UUID sessionId;

    @Column(name = "status", nullable = false)
    private String status;

    public AttendanceRecordJpaEntity() {}

    public AttendanceRecordJpaEntity(UUID id, UUID enrollmentId, UUID sessionId, String status) {
        this.id = id;
        this.enrollmentId = enrollmentId;
        this.sessionId = sessionId;
        this.status = status;
    }

    public AttendanceRecord toDomaine() {
        return new AttendanceRecord(
                enrollmentId,
                new ml.kalanblowso.attendance.domain.vo.AttendanceSessionId(sessionId),
                status
        );
    }
}
