package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Commande de suppression d'un rattachement ou relation par identifiant.
 */
public record SupprimerRattachementCmd(
        Id id
) {
}
