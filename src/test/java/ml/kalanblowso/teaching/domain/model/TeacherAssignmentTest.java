package ml.kalanblowso.teaching.domain.model;

import ml.kalanblowso.teaching.domain.vo.TeacherId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TeacherAssignmentTest {

    @Test
    void shouldCreateAssignmentWithAllFields() {
        TeacherId teacherId = new TeacherId(UUID.randomUUID());

        TeacherAssignment assignment = new TeacherAssignment(
                teacherId,
                "CLASSE-B",
                "periode-1",
                "MAT-002"
        );

        assertThat(assignment.teacherId()).isEqualTo(teacherId);
        assertThat(assignment.classId()).isEqualTo("CLASSE-B");
        assertThat(assignment.period()).isEqualTo("periode-1");
        assertThat(assignment.subjectId()).isEqualTo("MAT-002");
    }

    @Test
    void shouldRejectNullTeacherId() {
        assertThatThrownBy(() -> new TeacherAssignment(
                null,
                "CLASSE-B",
                "periode-1",
                "MAT-002"
        )).isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullPeriod() {
        assertThatThrownBy(() -> new TeacherAssignment(
                new TeacherId(UUID.randomUUID()),
                "CLASSE-B",
                null,
                "MAT-002"
        )).isInstanceOf(NullPointerException.class);
    }
}
