package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;

/**
 * Commande de creation d'une relation hierarchique entre unites geographiques.
 */
public record CreerRelationHierarchiqueGeographiqueCmd(
        Id uniteParentId,
        Id uniteEnfantId,
        LocalDate debut,
        LocalDate fin
) {
}
