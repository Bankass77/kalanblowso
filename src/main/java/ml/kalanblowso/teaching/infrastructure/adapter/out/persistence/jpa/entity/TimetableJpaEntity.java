package ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.teaching.domain.model.Timetable;
import ml.kalanblowso.teaching.domain.model.TimetableStatus;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "timetable")
public class TimetableJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "class_id", columnDefinition = "UUID", nullable = false)
    private UUID classId;

    @Column(name = "day_date")
    private LocalDate dayDate;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "subject_id", columnDefinition = "UUID")
    private UUID subjectId;

    @Column(name = "subject_label")
    private String subjectLabel;

    @Column(name = "teacher_id", columnDefinition = "UUID")
    private UUID teacherId;

    @Column(name = "room_id", nullable = false)
    private String roomId;

    @Column(name = "period", nullable = false)
    private String period;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TimetableStatus status;

    @Column(name = "moved_note")
    private String movedNote;

    @Column(name = "replaces_slot_id", columnDefinition = "UUID")
    private UUID replacesSlotId;

    public TimetableJpaEntity() {}

    public static TimetableJpaEntity fromDomaine(Timetable t) {
        TimetableJpaEntity e = new TimetableJpaEntity();
        e.id = t.id();
        e.classId = t.classId();
        e.dayDate = t.dayDate();
        e.startTime = t.startTime();
        e.endTime = t.endTime();
        e.subjectId = t.subjectId();
        e.subjectLabel = t.subjectLabel();
        e.teacherId = t.teacherId();
        e.roomId = t.roomId();
        e.period = t.period();
        e.status = t.status();
        e.movedNote = t.movedNote();
        e.replacesSlotId = t.replacesSlotId();
        return e;
    }

    public Timetable toDomaine() {
        return new Timetable(id, classId, dayDate, startTime, endTime, subjectId, subjectLabel, teacherId, roomId, period, status, movedNote, replacesSlotId);
    }
}
