package ml.kalanblowso.teaching.application.port.input;

import ml.kalanblowso.teaching.api.TimetableSlotView;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface GetClassScheduleUseCase {
    List<TimetableSlotView> getClassSchedule(UUID classId, LocalDate from, LocalDate to);
}
