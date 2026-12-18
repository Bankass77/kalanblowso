package ml.kalanblowso.organization.domain.dto;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;

/**
 * DTO de lecture d'une relation hierarchique entre unites geographiques.
 */
public record RelationHierarchiqueGeographiqueDto(
        Id id,
        Id uniteParentId,
        Id uniteEnfantId,
        LocalDate debut,
        LocalDate fin
) {
}
