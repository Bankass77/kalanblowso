package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de changement de statut d'une structure administrative.
 */
public record ChangerStatutStructureAdministrativeCmd(
        Id id,
        StatutStructureAdministrative statut
) {
}
