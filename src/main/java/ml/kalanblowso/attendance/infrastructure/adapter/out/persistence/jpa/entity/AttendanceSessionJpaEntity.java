package ml.kalanblowso.attendance.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.attendance.domain.model.AttendanceSession;
import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "attendance_session")
public class AttendanceSessionJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "class_id", nullable = false)
    private String classId;

    @Column(name = "period", nullable = false)
    private String period;

    public AttendanceSessionJpaEntity() {}

    public AttendanceSessionJpaEntity(UUID id, String classId, String period) {
        this.id = id;
        this.classId = classId;
        this.period = period;
    }

    public AttendanceSession toDomaine() {
        return new AttendanceSession(
                new AttendanceSessionId(id),
                classId, period
        );
    }
}
