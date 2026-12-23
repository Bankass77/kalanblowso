package ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.teaching.domain.model.TeacherAssignment;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "teacher_assignment")
public class TeacherAssignmentJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "teacher_id", columnDefinition = "UUID", nullable = false)
    private UUID teacherId;

    @Column(name = "class_id", nullable = false)
    private String classId;

    @Column(name = "period", nullable = false)
    private String period;

    @Column(name = "subject_id", nullable = false)
    private String subjectId;

    public TeacherAssignmentJpaEntity() {}

    public TeacherAssignmentJpaEntity(UUID id, UUID teacherId, String classId, String period, String subjectId) {
        this.id = id;
        this.teacherId = teacherId;
        this.classId = classId;
        this.period = period;
        this.subjectId = subjectId;
    }

    public TeacherAssignment toDomaine() {
        return new ml.kalanblowso.teaching.domain.model.TeacherAssignment(
                new ml.kalanblowso.teaching.domain.vo.TeacherId(teacherId),
                classId, period, subjectId
        );
    }
}
