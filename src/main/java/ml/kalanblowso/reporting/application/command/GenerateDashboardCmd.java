package ml.kalanblowso.reporting.application.command;

import ml.kalanblowso.reporting.domain.model.DashboardKind;

import java.util.Objects;

public record GenerateDashboardCmd(
        DashboardKind kind,
        String scopeId,
        String anneeScolaire
) {
    public GenerateDashboardCmd {
        Objects.requireNonNull(kind, "Le type de tableau de bord est obligatoire");
        Objects.requireNonNull(scopeId, "L'identifiant de perimetre est obligatoire");
    }
}
