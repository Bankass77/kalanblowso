package ml.kalanblowso.reporting.domain.model;

import ml.kalanblowso.reporting.domain.vo.ReportId;

import java.util.Map;
import java.util.Objects;

/**
 * Tableau de bord d'un etablissement : indicateurs du read model,
 * strictement limites au perimetre de cet etablissement.
 */
public record EstablishmentDashboard(
        ReportId id,
        String establishmentId,
        Map<String, Double> indicators
) {
    public EstablishmentDashboard {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(establishmentId, "L'identifiant etablissement est obligatoire");
        indicators = Map.copyOf(Objects.requireNonNull(indicators, "Les indicateurs sont obligatoires"));
    }
}
