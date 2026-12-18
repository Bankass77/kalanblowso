package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Agrégat UniteGeographique.
 * La relation parent-enfant est portée par RelationHierarchiqueGeographique.
 */
public record UniteGeographique(
        Id id,
        String code,
        String nom,
        Id typeUniteGeographiqueId,
        StatutUniteGeographique statut
) {
    public UniteGeographique {
        ModelValidation.requiredId(id, "L'identifiant");
        code = ModelValidation.requiredText(code, "Le code métier");
        nom = ModelValidation.normalizedName(nom, "Le nom");
        ModelValidation.requiredId(typeUniteGeographiqueId, "Le type d'unité géographique");
        if (statut == null) throw new NullPointerException("Le statut est obligatoire");
    }
}
