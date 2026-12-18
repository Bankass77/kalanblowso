package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Agrégat StructureAdministrative.
 * Aucun parent n'est modélisé ici : la stratégie de hiérarchie administrative
 * reste explicitement à arbitrer ultérieurement.
 */
public record StructureAdministrative(
        Id id,
        String code,
        String nom,
        Id typeStructureAdministrativeId,
        StatutStructureAdministrative statut
) {
    public StructureAdministrative {
        ModelValidation.requiredId(id, "L'identifiant");
        code = ModelValidation.requiredText(code, "Le code métier");
        nom = ModelValidation.normalizedName(nom, "Le nom");
        ModelValidation.requiredId(typeStructureAdministrativeId, "Le type de structure");
        if (statut == null) throw new NullPointerException("Le statut est obligatoire");
    }
}
