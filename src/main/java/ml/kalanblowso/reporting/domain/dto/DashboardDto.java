package ml.kalanblowso.reporting.domain.dto;

import ml.kalanblowso.reporting.domain.model.DashboardKind;
import ml.kalanblowso.reporting.domain.vo.ReportId;

import java.util.Map;

public record DashboardDto(
        ReportId id,
        DashboardKind kind,
        String scopeId,
        Map<String, Double> indicators
) {
}
