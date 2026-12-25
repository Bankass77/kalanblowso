package ml.kalanblowso.identityaccess.domain.model;

import ml.kalanblowso.identityaccess.domain.vo.PermissionId;

/**
 * Agrégat Permission. Une permission autorise une action sur une ressource.
 */
public record Permission(
        PermissionId id,
        String code,
        String libelle,
        String ressource,
        String action
) {
    public Permission {
        ModelValidation.requiredId(id, "L'identifiant");
        code = ModelValidation.requiredText(code, "Le code");
        ressource = ModelValidation.requiredText(ressource, "La ressource");
        action = ModelValidation.requiredText(action, "L'action");
    }
}
