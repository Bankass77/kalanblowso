package ml.kalanblowso.identityaccess.domain.model;

import ml.kalanblowso.identityaccess.domain.vo.UserId;

/**
 * Agrégat Utilisateur.
 * Un utilisateur est distinct d'une personne (Student Registry / personne morale).
 */
public record User(
        UserId id,
        String login,
        String passwordHash,
        boolean actif
) {
    public User {
        ModelValidation.requiredId(id, "L'identifiant");
        login = ModelValidation.requiredText(login, "Le login");
        passwordHash = ModelValidation.requiredText(passwordHash, "Le mot de passe hache");
    }
}
