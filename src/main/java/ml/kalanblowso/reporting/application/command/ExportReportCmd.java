package ml.kalanblowso.reporting.application.command;

import ml.kalanblowso.reporting.domain.model.DashboardKind;

import java.util.Objects;
import java.util.Set;

public record ExportReportCmd(
        DashboardKind kind,
        String scopeId,
        String requesterId,
        Set<String> requesterRoles
) {
    public ExportReportCmd {
        Objects.requireNonNull(kind, "Le type de tableau de bord est obligatoire");
        Objects.requireNonNull(scopeId, "L'identifiant de perimetre est obligatoire");
        Objects.requireNonNull(requesterId, "Le demandeur est obligatoire");
        requesterRoles = Set.copyOf(Objects.requireNonNull(requesterRoles, "Les roles du demandeur sont obligatoires"));
    }
}
