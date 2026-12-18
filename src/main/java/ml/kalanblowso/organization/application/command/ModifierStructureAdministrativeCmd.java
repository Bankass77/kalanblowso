package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de modification d'une structure administrative.
 */
public record ModifierStructureAdministrativeCmd(
        Id id,
        String code,
        String nom,
        Id typeStructureAdministrativeId,
        StatutStructureAdministrative statut
) {
}
