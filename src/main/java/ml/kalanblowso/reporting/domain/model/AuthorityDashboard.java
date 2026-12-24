package ml.kalanblowso.reporting.domain.model;

import ml.kalanblowso.reporting.domain.vo.ReportId;

import java.util.Map;
import java.util.Objects;

/**
 * Tableau de bord d'une autorite (inspection / administration).
 */
public record AuthorityDashboard(
        ReportId id,
        String authorityId,
        Map<String, Double> indicators
) {
    public AuthorityDashboard {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(authorityId, "L'identifiant autorite est obligatoire");
        indicators = Map.copyOf(Objects.requireNonNull(indicators, "Les indicateurs sont obligatoires"));
    }
}
