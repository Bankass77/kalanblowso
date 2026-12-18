package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande d'activation/desactivation d'un referentiel.
 */
public record ActiverDesactiverReferentielCmd(
        Id id,
        boolean actif
) {
}
