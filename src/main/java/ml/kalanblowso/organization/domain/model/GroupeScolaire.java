package ml.kalanblowso.organization.domain.model;

import ml.kalanblowso.organization.domain.vo.Id;

import java.util.UUID;

/**
 * Agrégat GroupeScolaire.
 * Son rattachement administratif est porté séparément par RattachementAdministratifGroupe.
 */
public record GroupeScolaire(
        Id id,
        String code,
        String nomOfficiel,
        String nomUsuel,
        StatutGroupeScolaire statut
) {
    public GroupeScolaire {
        ModelValidation.requiredId(id, "L'identifiant");
        code = ModelValidation.requiredText(code, "Le code métier");
        nomOfficiel = ModelValidation.normalizedName(nomOfficiel, "Le nom officiel");
        nomUsuel = nomUsuel == null ? null : ModelValidation.normalizedName(nomUsuel, "Le nom usuel");
        if (statut == null) throw new NullPointerException("Le statut est obligatoire");
    }
}
