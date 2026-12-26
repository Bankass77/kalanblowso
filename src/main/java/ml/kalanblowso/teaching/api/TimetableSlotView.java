package ml.kalanblowso.teaching.api;

import java.time.LocalTime;
import java.util.UUID;

public record TimetableSlotView(
        UUID id,
        LocalTime startTime,
        LocalTime endTime,
        String subjectLabel,
        UUID teacherId,
        String roomId,
        String status,
        String movedNote
) {
}
