package ml.kalanblowso.identityaccess.application.command;

import java.util.UUID;

/**
 * Commande de creation d'un utilisateur.
 */
public record CreateUserCmd(
        String login,
        String passwordHash,
        UUID actorId,
        String reason,
        String operation
) {
}
