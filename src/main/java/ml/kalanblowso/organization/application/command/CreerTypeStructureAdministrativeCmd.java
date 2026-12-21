package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutReference;

import java.util.UUID;

/**
 * Commande de creation d'un type de structure administrative.
 */
public record CreerTypeStructureAdministrativeCmd(
        String code,
        String libelle,
        String description,
        StatutReference statut,
        UUID actorId,
        String reason,
        String operation
) {
}
