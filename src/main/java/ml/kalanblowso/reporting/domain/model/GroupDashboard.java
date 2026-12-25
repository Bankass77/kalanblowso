package ml.kalanblowso.reporting.domain.model;

import ml.kalanblowso.reporting.domain.vo.ReportId;

import java.util.Map;
import java.util.Objects;

/**
 * Tableau de bord consolide d'un groupe d'etablissements.
 */
public record GroupDashboard(
        ReportId id,
        String groupId,
        Map<String, Double> indicators
) {
    public GroupDashboard {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(groupId, "L'identifiant groupe est obligatoire");
        indicators = Map.copyOf(Objects.requireNonNull(indicators, "Les indicateurs sont obligatoires"));
    }
}
