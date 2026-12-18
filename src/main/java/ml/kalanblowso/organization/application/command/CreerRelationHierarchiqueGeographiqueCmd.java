package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Commande de creation d'une relation hierarchique geographique.
 */
public record CreerRelationHierarchiqueGeographiqueCmd(
        Id uniteParentId,
        Id uniteEnfantId,
        LocalDate debut,
        LocalDate fin,
        UUID actorId,
        String reason,
        String operation
) {
}
