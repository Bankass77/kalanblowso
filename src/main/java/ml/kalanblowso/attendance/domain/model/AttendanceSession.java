package ml.kalanblowso.attendance.domain.model;

import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;

import java.util.Objects;
import java.util.UUID;

/**
 * Seance d'appel pour une classe donnee.
 */
public record AttendanceSession(
        AttendanceSessionId id,
        String classId,
        String period
) {
    public AttendanceSession {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(classId, "L'identifiant classe est obligatoire");
        Objects.requireNonNull(period, "La periode est obligatoire");
    }
}
