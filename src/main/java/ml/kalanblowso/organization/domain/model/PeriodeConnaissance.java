package ml.kalanblowso.organization.domain.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Période de connaissance système semi-ouverte : [debut, fin[.
 * Les instants sont attendus en UTC.
 */
public record PeriodeConnaissance(Instant debut, Instant fin) {
    public PeriodeConnaissance {
        Objects.requireNonNull(debut, "L'instant de début est obligatoire");
        if (fin != null && !fin.isAfter(debut)) {
            throw new IllegalArgumentException("La fin doit être strictement postérieure au début");
        }
    }

    public boolean contient(Instant instant) {
        Objects.requireNonNull(instant, "L'instant est obligatoire");
        return !instant.isBefore(debut) && (fin == null || instant.isBefore(fin));
    }
}
