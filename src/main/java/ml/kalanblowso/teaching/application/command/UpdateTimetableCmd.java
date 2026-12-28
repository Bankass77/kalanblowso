package ml.kalanblowso.teaching.application.command;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record UpdateTimetableCmd(
        UUID id,
        UUID classId,
        LocalDate dayDate,
        LocalTime startTime,
        LocalTime endTime,
        UUID subjectId,
        String subjectLabel,
        UUID teacherId,
        String roomId,
        String period
) {
    public UpdateTimetableCmd {
        if (subjectId == null) throw new IllegalArgumentException("La matiere est obligatoire");
    }
}
