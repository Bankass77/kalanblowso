package ml.kalanblowso.progression.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Conseil de classe qui prend les decisions de progression.
 * campaignId rattache le conseil a une campagne de progression (nullable :
 * aucun cas d'usage ne cree encore de conseil).
 */
public record ClassCouncil(
        UUID id,
        String classId,
        String periodId,
        UUID campaignId
) {
    public ClassCouncil {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(classId, "L'identifiant classe est obligatoire");
        Objects.requireNonNull(periodId, "L'identifiant periode est obligatoire");
    }
}
