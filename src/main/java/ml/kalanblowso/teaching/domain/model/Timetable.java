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
        String movedNote,
        UUID replacesSlotId
) {
    public Timetable {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(classId, "L'identifiant classe est obligatoire");
        Objects.requireNonNull(dayDate, "La date est obligatoire");
        Objects.requireNonNull(startTime, "L'heure de debut est obligatoire");
        Objects.requireNonNull(endTime, "L'heure de fin est obligatoire");
        Objects.requireNonNull(subjectId, "La matiere est obligatoire");
        Objects.requireNonNull(roomId, "L'identifiant salle est obligatoire");
        status = status == null ? TimetableStatus.PLANNED : status;
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("L'heure de fin doit etre apres l'heure de debut");
        }
        if (subjectLabel != null && subjectLabel.isBlank()) {
            subjectLabel = null;
        }
    }

    public boolean isCancelled() {
        return status == TimetableStatus.CANCELLED;
    }

    public boolean isMoved() {
        return status == TimetableStatus.MOVED;
    }

    public boolean occupiesSlot() {
        return status != TimetableStatus.CANCELLED && status != TimetableStatus.MOVED;
    }
}
