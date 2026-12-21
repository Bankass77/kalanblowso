package ml.kalanblowso.identityaccess.api;

import java.util.UUID;

/**
 * Vue publique d'un utilisateur (donnes exposees via l'API REST).
 */
public record UserView(
        UUID id,
        String login,
        boolean actif
) {
}
