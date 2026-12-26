package ml.kalanblowso.identityaccess.application.command;

import java.util.UUID;

/**
 * Commande de mise à jour d'un utilisateur.
 */
public record UpdateUserCmd(
        String login,
        Boolean actif
) {
}
