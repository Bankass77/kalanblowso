package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.application.command.CreateTeacherAssignmentCmd;
import ml.kalanblowso.teaching.application.port.output.TeacherAssignmentRepository;
import ml.kalanblowso.teaching.domain.model.TeacherAssignment;
import ml.kalanblowso.teaching.domain.vo.TeacherId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AssignTeacherServiceTest {

    @Test
    void shouldRejectConflictingAssignmentForSameTeacherAndPeriod() {
        TeacherAssignmentRepository repository = mock(TeacherAssignmentRepository.class);
        AssignTeacherService service = new AssignTeacherService(repository);
        TeacherId teacherId = new TeacherId(UUID.randomUUID());
        when(repository.findByTeacherIdAndPeriod(teacherId, "periode-1"))
                .thenReturn(List.of(new TeacherAssignment(teacherId, "CLASSE-A", "periode-1", "MAT-001")));

        CreateTeacherAssignmentCmd cmd = new CreateTeacherAssignmentCmd(
                teacherId, "CLASSE-B", "periode-1", "MAT-002");

        assertThatThrownBy(() -> service.assign(cmd))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("conflit");
    }

    @Test
    void shouldSaveAssignmentWhenNoConflict() {
        TeacherAssignmentRepository repository = mock(TeacherAssignmentRepository.class);
        AssignTeacherService service = new AssignTeacherService(repository);
        TeacherId teacherId = new TeacherId(UUID.randomUUID());
        when(repository.findByTeacherIdAndPeriod(teacherId, "periode-1")).thenReturn(List.of());

        service.assign(new CreateTeacherAssignmentCmd(teacherId, "CLASSE-A", "periode-1", "MAT-001"));

        verify(repository).save(org.mockito.ArgumentMatchers.any(TeacherAssignment.class));
    }
}
