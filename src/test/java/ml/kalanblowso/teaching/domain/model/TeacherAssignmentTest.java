package ml.kalanblowso.teaching.domain.model;

import ml.kalanblowso.teaching.domain.vo.TeacherId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TeacherAssignmentTest {

    @Test
    void shouldRejectConflictingAssignment() {
        TeacherId teacherId = new TeacherId(UUID.randomUUID());

        TeacherAssignment first = new TeacherAssignment(
                teacherId,
                "CLASSE-A",
                "periode-1",
                "MAT-001"
        );

        assertThatThrownBy(() -> new TeacherAssignment(
                teacherId,
                "CLASSE-B",
                "periode-1",
                "MAT-002"
        ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("conflit");
    }
}
