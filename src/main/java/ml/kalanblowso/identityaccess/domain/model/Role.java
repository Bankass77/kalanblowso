package ml.kalanblowso.identityaccess.domain.model;

import ml.kalanblowso.identityaccess.domain.vo.RoleId;

/**
 * Agrégat Rôle. Un rôle regroupe des permissions.
 */
public record Role(
        RoleId id,
        String code,
        String libelle,
        boolean systeme,
        boolean actif
) {
    public Role {
        ModelValidation.requiredId(id, "L'identifiant");
        code = ModelValidation.requiredText(code, "Le code");
        libelle = ModelValidation.requiredText(libelle, "Le libelle");
    }
}
