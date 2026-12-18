package ml.kalanblowso.organization.domain.dto;

import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import ml.kalanblowso.organization.domain.vo.Id;

/**
 * DTO de lecture d'une structure administrative.
 */
public record StructureAdministrativeDto(
        Id id,
        String code,
        String nom,
        Id typeStructureAdministrativeId,
        StatutStructureAdministrative statut
) {
}
