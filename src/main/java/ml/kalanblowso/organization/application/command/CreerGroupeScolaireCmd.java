package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;

import java.util.UUID;

/**
 * Commande de creation d'un groupe scolaire.
 */
public record CreerGroupeScolaireCmd(
        String code,
        String nomOfficiel,
        String nomUsuel,
        StatutGroupeScolaire statut,
        UUID actorId,
        String reason,
        String operation
) {
}
