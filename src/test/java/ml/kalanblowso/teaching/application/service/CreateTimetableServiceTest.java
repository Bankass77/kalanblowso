package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.application.command.CreateTimetableCmd;
import ml.kalanblowso.teaching.application.port.in.CreateTimetableUseCase;
import ml.kalanblowso.teaching.application.port.output.TimetableRepository;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class CreateTimetableServiceTest {

    @Test
    void shouldDetectRoomConflict() {
        TimetableRepository timetableRepository = mock(TimetableRepository.class);
        CreateTimetableUseCase service = new CreateTimetableService(timetableRepository);

        CreateTimetableCmd cmd = new CreateTimetableCmd(
                UUID.randomUUID(),
                "CLASSE-A",
                "periode-1",
                "SALLE-101"
        );

        when(timetableRepository.existsByRoomAndPeriod("SALLE-101", "periode-1"))
                .thenReturn(true);

        assertThatThrownBy(() -> service.create(cmd))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("conflit");
    }
}
