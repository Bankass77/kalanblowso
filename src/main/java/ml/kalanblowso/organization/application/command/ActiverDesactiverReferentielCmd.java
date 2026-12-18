package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

import java.util.UUID;

/**
 * Commande d'activation/desactivation d'un referentiel.
 */
public record ActiverDesactiverReferentielCmd(
        Id id,
        boolean actif,
        UUID actorId,
        String reason,
        String operation
) {
}
