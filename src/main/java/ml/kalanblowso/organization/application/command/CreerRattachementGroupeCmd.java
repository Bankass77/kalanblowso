package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Commande de creation d'un rattachement etablissement <-> groupe scolaire.
 */
public record CreerRattachementGroupeCmd(
        Id etablissementId,
        Id groupeScolaireId,
        LocalDate debut,
        LocalDate fin,
        UUID actorId,
        String reason,
        String operation
) {
}
