package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.UUID;

/**
 * Commande de modification d'un type de structure administrative.
 */
public record ModifierTypeStructureAdministrativeCmd(
        Id id,
        String code,
        String libelle,
        String description,
        StatutReference statut,
        UUID actorId,
        String reason,
        String operation
) {
}
