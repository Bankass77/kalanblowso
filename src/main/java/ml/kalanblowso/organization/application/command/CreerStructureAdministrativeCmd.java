package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import ml.kalanblowso.organization.domain.vo.Id;

import java.util.UUID;

/**
 * Commande de creation d'une structure administrative.
 */
public record CreerStructureAdministrativeCmd(
        String code,
        String nom,
        Id typeStructureAdministrativeId,
        StatutStructureAdministrative statut,
        UUID actorId,
        String reason,
        String operation
) {
}
