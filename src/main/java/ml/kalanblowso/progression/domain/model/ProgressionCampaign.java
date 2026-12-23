package ml.kalanblowso.progression.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Campagne de progression regroupant plusieurs conseils de classe.
 */
public record ProgressionCampaign(
        UUID id,
        String periodId,
        String establishmentId
) {
    public ProgressionCampaign {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(periodId, "L'identifiant periode est obligatoire");
        Objects.requireNonNull(establishmentId, "L'identifiant etablissement est obligatoire");
    }
}
