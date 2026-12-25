package ml.kalanblowso.teaching.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Emploi du temps : identifie un creneau (classe, periode, salle).
 */
public record Timetable(
        UUID id,
        String classId,
        String period,
        String roomId
) {
    public Timetable {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(classId, "L'identifiant classe est obligatoire");
        Objects.requireNonNull(period, "La periode est obligatoire");
        Objects.requireNonNull(roomId, "L'identifiant salle est obligatoire");
    }
}
