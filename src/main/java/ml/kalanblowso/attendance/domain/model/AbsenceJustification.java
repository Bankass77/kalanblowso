package ml.kalanblowso.attendance.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Justification d'absence pour un enregistrement de presence.
 */
public record AbsenceJustification(
        UUID id,
        UUID attendanceRecordId,
        String document,
        String decision
) {
    public AbsenceJustification {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(attendanceRecordId, "L'identifiant enregistrement est obligatoire");
    }
}
