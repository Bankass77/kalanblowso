package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de modification d'un groupe scolaire.
 */
public record ModifierGroupeScolaireCmd(
        Id id,
        String code,
        String nomOfficiel,
        String nomUsuel,
        StatutGroupeScolaire statut
) {
}
