package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

/**
 * Agrégat Etablissement.
 * Les rattachements groupe, administratif et géographique sont des agrégats autonomes.
 * La commune courante est portée par RattachementGeographiqueEtablissement.
 */
public record Etablissement(
        Id id,
        String code,
        String nomOfficiel,
        String nomUsuel,
        String adresse,
        Double latitude,
        Double longitude,
        Id typeEtablissementId,
        Id statutJuridiqueId,
        StatutEtablissement statut
) {
    public Etablissement {
        ModelValidation.requiredId(id, "L'identifiant");
        code = ModelValidation.requiredText(code, "Le code métier");
        nomOfficiel = ModelValidation.normalizedName(nomOfficiel, "Le nom officiel");
        nomUsuel = nomUsuel == null ? null : ModelValidation.normalizedName(nomUsuel, "Le nom usuel");
        adresse = ModelValidation.optionalText(adresse);
        ModelValidation.validateCoordinates(latitude, longitude);
        ModelValidation.requiredId(typeEtablissementId, "Le type d'établissement");
        ModelValidation.requiredId(statutJuridiqueId, "Le statut juridique");
        if (statut == null) throw new NullPointerException("Le statut est obligatoire");
    }
}
