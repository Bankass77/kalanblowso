package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.application.command.CreateTimetableCmd;
import ml.kalanblowso.teaching.application.port.in.CreateTimetableUseCase;
import ml.kalanblowso.teaching.application.port.output.TeacherRepository;
import ml.kalanblowso.teaching.application.port.output.TimetableRepository;
import ml.kalanblowso.teaching.domain.model.Timetable;
import ml.kalanblowso.teaching.domain.model.TimetableStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class CreateTimetableServiceTest {

    @Test
    void shouldDetectRoomConflict() {
        TimetableRepository timetableRepository = mock(TimetableRepository.class);
        TeacherRepository teacherRepository = mock(TeacherRepository.class);
        when(teacherRepository.existsById(any())).thenReturn(true);
        CreateTimetableUseCase service = new CreateTimetableService(timetableRepository, teacherRepository);

        UUID classId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2026, 9, 1);

        CreateTimetableCmd cmd = new CreateTimetableCmd(
                UUID.randomUUID(),
                classId,
                day,
                LocalTime.of(8, 0),
                LocalTime.of(9, 0),
                UUID.randomUUID(),
                "Maths",
                teacherId,
                "SALLE-101",
                "periode-1",
                TimetableStatus.PLANNED,
                null,
                null
        );

        Timetable existingRoomSlot = new Timetable(
                UUID.randomUUID(),
                UUID.randomUUID(),
                day,
                LocalTime.of(8, 30),
                LocalTime.of(9, 30),
                UUID.randomUUID(),
                "Histoire",
                UUID.randomUUID(),
                "SALLE-101",
                "periode-1",
                TimetableStatus.PLANNED,
                null,
                null
        );

        when(timetableRepository.findByClassIdAndDayDateOrderByStartTimeAsc(classId, day)).thenReturn(List.of());
        when(timetableRepository.findByTeacherIdAndDayDate(teacherId, day)).thenReturn(List.of());
        when(timetableRepository.findByRoomIdAndDayDate("SALLE-101", day)).thenReturn(List.of(existingRoomSlot));

        assertThatThrownBy(() -> service.create(cmd))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Conflit salle");
        verify(timetableRepository, never()).save(any());
    }

    @Test
    void shouldSaveTimetableWhenNoConflict() {
        TimetableRepository timetableRepository = mock(TimetableRepository.class);
        TeacherRepository teacherRepository = mock(TeacherRepository.class);
        when(teacherRepository.existsById(any())).thenReturn(true);
        CreateTimetableUseCase service = new CreateTimetableService(timetableRepository, teacherRepository);
        UUID id = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2026, 9, 1);

        CreateTimetableCmd cmd = new CreateTimetableCmd(
                id,
                classId,
                day,
                LocalTime.of(8, 0),
                LocalTime.of(9, 0),
                UUID.randomUUID(),
                "Maths",
                teacherId,
                "SALLE-101",
                "periode-1",
                TimetableStatus.PLANNED,
                null,
                null
        );

        when(timetableRepository.findByClassIdAndDayDateOrderByStartTimeAsc(classId, day)).thenReturn(List.of());
        when(timetableRepository.findByTeacherIdAndDayDate(teacherId, day)).thenReturn(List.of());
        when(timetableRepository.findByRoomIdAndDayDate("SALLE-101", day)).thenReturn(List.of());

        UUID result = service.create(cmd);

        assertThat(result).isEqualTo(id);
        verify(timetableRepository).save(argThat(t ->
                t.id().equals(id)
                        && t.classId().equals(classId)
                        && t.subjectLabel().equals("Maths")
                        && t.status() == TimetableStatus.PLANNED));
    }

    @Test
    void shouldRejectUnknownTeacher() {
        TimetableRepository timetableRepository = mock(TimetableRepository.class);
        TeacherRepository teacherRepository = mock(TeacherRepository.class);
        when(teacherRepository.existsById(any())).thenReturn(false);
        CreateTimetableUseCase service = new CreateTimetableService(timetableRepository, teacherRepository);

        UUID classId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2026, 9, 1);
        CreateTimetableCmd cmd = new CreateTimetableCmd(
                UUID.randomUUID(), classId, day,
                LocalTime.of(8, 0), LocalTime.of(9, 0),
                UUID.randomUUID(), "Maths", teacherId,
                "SALLE-101", "periode-1", TimetableStatus.PLANNED, null, null
        );

        assertThatThrownBy(() -> service.create(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Enseignant introuvable");
        verify(timetableRepository, never()).save(any());
    }
}
