package ml.kalanblowso.attendance.domain.model;

import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;

import java.util.Objects;
import java.util.UUID;

/**
 * Enregistrement de presence pour un apprenant lie a une inscription et une seance.
 */
public record AttendanceRecord(
        UUID enrollmentId,
        AttendanceSessionId sessionId,
        String status
) {
    public AttendanceRecord {
        Objects.requireNonNull(enrollmentId, "L'identifiant inscription est obligatoire");
        Objects.requireNonNull(sessionId, "L'identifiant seance est obligatoire");
        Objects.requireNonNull(status, "Le statut est obligatoire");
    }
}
