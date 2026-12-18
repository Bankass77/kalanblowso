package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de creation d'un groupe scolaire.
 */
public record CreerGroupeScolaireCmd(
        String code,
        String nomOfficiel,
        String nomUsuel,
        StatutGroupeScolaire statut
) {
}
