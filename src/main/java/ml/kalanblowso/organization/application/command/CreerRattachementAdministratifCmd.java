package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;

/**
 * Commande de creation d'un rattachement administratif etablissement <-> structure administrative.
 */
public record CreerRattachementAdministratifCmd(
        Id etablissementId,
        Id structureAdministrativeId,
        LocalDate debut,
        LocalDate fin
) {
}
