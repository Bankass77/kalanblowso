package ml.kalanblowso.reporting.application.command;

import ml.kalanblowso.reporting.domain.model.DashboardKind;

import java.util.Objects;

/**
 * Demande d'export. L'identite et les roles du demandeur ne transitent
 * jamais par le corps de requete : ils sont portes par le contexte de
 * securite (serie identityaccess I1-I6, en attente) et passes au service.
 */
public record ExportReportCmd(
        DashboardKind kind,
        String scopeId
) {
    public ExportReportCmd {
        Objects.requireNonNull(kind, "Le type de tableau de bord est obligatoire");
        Objects.requireNonNull(scopeId, "L'identifiant de perimetre est obligatoire");
    }
}
