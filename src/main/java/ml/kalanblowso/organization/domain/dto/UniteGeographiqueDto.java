package ml.kalanblowso.organization.domain.dto;

import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * DTO de lecture d'une unite geographique.
 */
public record UniteGeographiqueDto(
        Id id,
        String code,
        String nom,
        Id typeUniteGeographiqueId,
        StatutUniteGeographique statut
) {
}
