package ml.kalanblowso.assessment.domain.model;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Bulletin d'un apprenant pour une periode donnee.
 */
public record ReportCard(
        UUID id,
        UUID learnerId,
        String periodId,
        List<ReportCardDetail> details,
        Double average
) {
    public ReportCard {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(learnerId, "L'identifiant apprenant est obligatoire");
        Objects.requireNonNull(periodId, "L'identifiant periode est obligatoire");
        Objects.requireNonNull(details, "Les details sont obligatoires");
        details = List.copyOf(details);
    }
}
