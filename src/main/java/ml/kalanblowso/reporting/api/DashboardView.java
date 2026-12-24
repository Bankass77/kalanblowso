package ml.kalanblowso.reporting.api;

import ml.kalanblowso.reporting.domain.model.DashboardKind;
import ml.kalanblowso.reporting.domain.vo.ReportId;

import java.util.Map;

/**
 * Vue publique d'un tableau de bord (perimetre et indicateurs).
 */
public record DashboardView(
        ReportId id,
        DashboardKind kind,
        String scopeId,
        Map<String, Double> indicators
) {
}
