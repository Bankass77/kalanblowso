package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.application.command.CreateTimetableCmd;
import ml.kalanblowso.teaching.application.port.in.CreateTimetableUseCase;
import ml.kalanblowso.teaching.application.port.output.TimetableRepository;
import ml.kalanblowso.teaching.domain.model.TimetableStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class CreateTimetableServiceTest {

    @Test
    void shouldDetectRoomConflict() {
        TimetableRepository timetableRepository = mock(TimetableRepository.class);
        CreateTimetableUseCase service = new CreateTimetableService(timetableRepository);

        CreateTimetableCmd cmd = new CreateTimetableCmd(
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDate.of(2026, 9, 1),
                LocalTime.of(8, 0),
                LocalTime.of(9, 0),
                "Maths",
                UUID.randomUUID(),
                "SALLE-101",
                "periode-1",
                TimetableStatus.PLANNED,
                null
        );

        when(timetableRepository.existsByRoomAndPeriod("SALLE-101", "periode-1"))
                .thenReturn(true);

        assertThatThrownBy(() -> service.create(cmd))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("conflit");
        verify(timetableRepository, never()).save(any());
    }

    @Test
    void shouldSaveTimetableWhenNoConflict() {
        TimetableRepository timetableRepository = mock(TimetableRepository.class);
        CreateTimetableUseCase service = new CreateTimetableService(timetableRepository);
        UUID id = UUID.randomUUID();
        UUID classId = UUID.randomUUID();

        CreateTimetableCmd cmd = new CreateTimetableCmd(
                id,
                classId,
                LocalDate.of(2026, 9, 1),
                LocalTime.of(8, 0),
                LocalTime.of(9, 0),
                "Maths",
                UUID.randomUUID(),
                "SALLE-101",
                "periode-1",
                TimetableStatus.PLANNED,
                null
        );

        when(timetableRepository.existsByRoomAndPeriod("SALLE-101", "periode-1")).thenReturn(false);

        UUID result = service.create(cmd);

        assertThat(result).isEqualTo(id);
        verify(timetableRepository).save(argThat(t ->
                t.id().equals(id)
                        && t.classId().equals(classId)
                        && t.subjectLabel().equals("Maths")
                        && t.status() == TimetableStatus.PLANNED));
    }
}
