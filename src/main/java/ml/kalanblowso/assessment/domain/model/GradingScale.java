package ml.kalanblowso.assessment.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Barème de notation (ex: 0 sur 20).
 */
public record GradingScale(
        UUID id,
        int min,
        int max
) {
    public GradingScale {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        if (min > max) {
            throw new IllegalArgumentException("Le minimum ne peut pas depasser le maximum");
        }
    }

    public boolean contains(int value) {
        return value >= min && value <= max;
    }
}
