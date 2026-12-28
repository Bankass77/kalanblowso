package ml.kalanblowso.teaching.domain.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Creneau d'emploi du temps.
 */
public record Timetable(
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
        String movedNote
) {
    public Timetable {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(classId, "L'identifiant classe est obligatoire");
        Objects.requireNonNull(dayDate, "La date est obligatoire");
        Objects.requireNonNull(startTime, "L'heure de debut est obligatoire");
        Objects.requireNonNull(endTime, "L'heure de fin est obligatoire");
        Objects.requireNonNull(subjectLabel, "La matiere est obligatoire");
        Objects.requireNonNull(roomId, "L'identifiant salle est obligatoire");
        status = status == null ? TimetableStatus.PLANNED : status;
    }
}
