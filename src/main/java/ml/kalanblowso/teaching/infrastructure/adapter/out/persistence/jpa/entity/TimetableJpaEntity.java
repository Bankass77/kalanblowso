package ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.teaching.domain.model.Timetable;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "timetable")
public class TimetableJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "class_id", nullable = false)
    private String classId;

    @Column(name = "period", nullable = false)
    private String period;

    @Column(name = "room_id", nullable = false)
    private String roomId;

    public TimetableJpaEntity() {}

    public TimetableJpaEntity(UUID id, String classId, String period, String roomId) {
        this.id = id;
        this.classId = classId;
        this.period = period;
        this.roomId = roomId;
    }

    public Timetable toDomaine() {
        return new ml.kalanblowso.teaching.domain.model.Timetable(
                id, classId, period, roomId
        );
    }
}
