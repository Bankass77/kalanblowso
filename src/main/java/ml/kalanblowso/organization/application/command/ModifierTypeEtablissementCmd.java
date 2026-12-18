package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de modification d'un type d'etablissement.
 */
public record ModifierTypeEtablissementCmd(
        Id id,
        String code,
        String libelle,
        String description,
        StatutReference statut
) {
}
