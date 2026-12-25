package ml.kalanblowso.identityaccess.domain.model;

import ml.kalanblowso.identityaccess.domain.vo.UserId;

/**
 * Perimetre d'autorisation d'un utilisateur (plateforme, autorite, groupe, etablissement ou ressource).
 */
public record UserScope(
        UserId userId,
        String scopeType,
        String scopeId,
        boolean actif
) {
    public UserScope {
        ModelValidation.requiredId(userId, "L'identifiant utilisateur");
        scopeType = ModelValidation.requiredText(scopeType, "Le type de perimetre");
        scopeId = ModelValidation.requiredText(scopeId, "L'identifiant de perimetre");
    }
}
