package ml.kalanblowso.teaching.application.command;

import ml.kalanblowso.teaching.domain.model.TimetableStatus;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record CreateTimetableCmd(
        UUID id,
        UUID classId,
        LocalDate dayDate,
        LocalTime startTime,
        LocalTime endTime,
        UUID subjectId,
        String subjectLabel,
        UUID teacherId,
        String roomId,
        String period,
        TimetableStatus status,
        String movedNote,
        UUID replacesSlotId
) {
    public CreateTimetableCmd {
        if (subjectId == null) {
            throw new IllegalArgumentException("La matiere est obligatoire");
        }
    }
}
