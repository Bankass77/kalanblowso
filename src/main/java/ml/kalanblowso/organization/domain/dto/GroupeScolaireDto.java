package ml.kalanblowso.organization.domain.dto;

import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * DTO de lecture d'un groupe scolaire.
 */
public record GroupeScolaireDto(
        Id id,
        String code,
        String nomOfficiel,
        String nomUsuel,
        StatutGroupeScolaire statut
) {
}
