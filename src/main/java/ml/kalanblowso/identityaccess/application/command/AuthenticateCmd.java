package ml.kalanblowso.identityaccess.application.command;

import ml.kalanblowso.identityaccess.domain.model.ModelValidation;

import java.util.Locale;

/**
 * Tentative d'authentification. Le login est normalise comme dans Account.
 * sourceKey = identifiant de la source (typiquement l'IP), pour le
 * verrouillage par source (IA-10).
 */
public record AuthenticateCmd(
        String login,
        String password,
        String sourceKey
) {
    public AuthenticateCmd {
        login = ModelValidation.requiredText(login, "Le login").toLowerCase(Locale.ROOT);
        sourceKey = ModelValidation.requiredText(sourceKey, "La source");
    }
}
