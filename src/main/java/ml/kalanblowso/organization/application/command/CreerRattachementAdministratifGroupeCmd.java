package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Commande de creation d'un rattachement administratif groupe scolaire <-> structure administrative.
 */
public record CreerRattachementAdministratifGroupeCmd(
        Id groupeScolaireId,
        Id structureAdministrativeId,
        LocalDate debut,
        LocalDate fin,
        UUID actorId,
        String reason,
        String operation
) {
}
