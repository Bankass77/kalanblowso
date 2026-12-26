package ml.kalanblowso.teaching.application.port.input;

import ml.kalanblowso.teaching.api.TimetableSlotView;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface GetDayScheduleUseCase {
    List<TimetableSlotView> getDaySchedule(UUID classId, LocalDate date);
}
