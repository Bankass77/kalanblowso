package ml.kalanblowso.examination.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Campagne d'examen officiel.
 */
public record ExamCampaign(
        UUID id,
        String name,
        String periodId
) {
    public ExamCampaign {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(name, "Le nom est obligatoire");
        Objects.requireNonNull(periodId, "L'identifiant periode est obligatoire");
    }
}
