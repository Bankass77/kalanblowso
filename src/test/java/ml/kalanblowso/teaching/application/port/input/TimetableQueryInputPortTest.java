package ml.kalanblowso.teaching.application.port.input;

import ml.kalanblowso.teaching.api.TimetableSlotView;
import ml.kalanblowso.teaching.application.port.output.TimetableRepository;
import ml.kalanblowso.teaching.domain.model.Timetable;
import ml.kalanblowso.teaching.domain.model.TimetableStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TimetableQueryInputPortTest {

    @Test
    void returnsDayScheduleSlots() {
        TimetableRepository repository = mock(TimetableRepository.class);
        TimetableQueryInputPort port = new TimetableQueryInputPort(repository);
        UUID classId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2026, 9, 1);
        when(repository.findByClassIdAndDayDateOrderByStartTimeAsc(classId, day)).thenReturn(List.of(
                new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(8,0), LocalTime.of(9,0), UUID.randomUUID(), "Maths", teacherId, "S1", "P1", TimetableStatus.PLANNED, null, null),
                new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(9,0), LocalTime.of(10,0), UUID.randomUUID(), "Français", teacherId, "S2", "P1", TimetableStatus.CANCELLED, "Prof absent", null)
        ));

        List<TimetableSlotView> result = port.getDaySchedule(classId, day);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).subjectLabel()).isEqualTo("Maths");
        assertThat(result.get(0).status()).isEqualTo("PLANNED");
        assertThat(result.get(1).movedNote()).isEqualTo("Prof absent");
    }

    @Test
    void returnsRangeScheduleSlots() {
        TimetableRepository repository = mock(TimetableRepository.class);
        TimetableQueryInputPort port = new TimetableQueryInputPort(repository);
        UUID classId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        LocalDate from = LocalDate.of(2026, 9, 1);
        LocalDate to = LocalDate.of(2026, 9, 7);
        when(repository.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, from, to)).thenReturn(List.of(
                new Timetable(UUID.randomUUID(), classId, from, LocalTime.of(8,0), LocalTime.of(9,0), UUID.randomUUID(), "Maths", teacherId, "S1", "P1", TimetableStatus.PLANNED, null, null)
        ));

        List<TimetableSlotView> result = port.getClassSchedule(classId, from, to);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().subjectLabel()).isEqualTo("Maths");
    }

    @Test
    void returnsEmptyListWhenNoDaySlots() {
        TimetableRepository repository = mock(TimetableRepository.class);
        TimetableQueryInputPort port = new TimetableQueryInputPort(repository);
        UUID classId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2026, 9, 1);
        when(repository.findByClassIdAndDayDateOrderByStartTimeAsc(classId, day)).thenReturn(List.of());

        List<TimetableSlotView> result = port.getDaySchedule(classId, day);

        assertThat(result).isEmpty();
    }

    @Test
    void returnsEmptyListWhenNoRangeSlots() {
        TimetableRepository repository = mock(TimetableRepository.class);
        TimetableQueryInputPort port = new TimetableQueryInputPort(repository);
        UUID classId = UUID.randomUUID();
        LocalDate from = LocalDate.of(2026, 9, 1);
        LocalDate to = LocalDate.of(2026, 9, 7);
        when(repository.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, from, to)).thenReturn(List.of());

        List<TimetableSlotView> result = port.getClassSchedule(classId, from, to);

        assertThat(result).isEmpty();
    }

    @Test
    void returnsRangeSlotsWhenFromEqualsTo() {
        TimetableRepository repository = mock(TimetableRepository.class);
        TimetableQueryInputPort port = new TimetableQueryInputPort(repository);
        UUID classId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2026, 9, 1);
        when(repository.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, day, day)).thenReturn(List.of(
                new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(10,0), LocalTime.of(11,0), UUID.randomUUID(), "Histoire", teacherId, "S2", "P1", TimetableStatus.PLANNED, null, null)
        ));

        List<TimetableSlotView> result = port.getClassSchedule(classId, day, day);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().startTime()).isEqualTo(LocalTime.of(10,0));
    }
}
