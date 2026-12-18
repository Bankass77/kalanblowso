package ml.kalanblowso.organization.application.command;

import ml.kalanblowso.organization.domain.vo.Id;

import java.util.UUID;

/**
 * Commande de suppression d'un rattachement.
 */
public record SupprimerRattachementCmd(
        Id id,
        UUID actorId,
        String reason,
        String operation
) {
}
