package ml.kalanblowso.organization.domain.dto;

import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * DTO de lecture d'un referentiel (type d'etablissement, type de structure, type d'unite geographique,
 * statut juridique).
 */
public record ReferentielDto(
        Id id,
        String code,
        String libelle,
        String description,
        StatutReference statut
) {
}
