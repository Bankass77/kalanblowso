package ml.kalanblowso.progression.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Conseil de classe qui prend les decisions de progression.
 */
public record ClassCouncil(
        UUID id,
        String classId,
        String periodId
) {
    public ClassCouncil {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(classId, "L'identifiant classe est obligatoire");
        Objects.requireNonNull(periodId, "L'identifiant periode est obligatoire");
    }
}
