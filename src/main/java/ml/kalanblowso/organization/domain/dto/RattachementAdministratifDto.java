package ml.kalanblowso.organization.domain.dto;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;

/**
 * DTO de lecture d'un rattachement administratif etablissement <-> structure administrative.
 */
public record RattachementAdministratifDto(
        Id id,
        Id etablissementId,
        Id structureAdministrativeId,
        LocalDate debut,
        LocalDate fin
) {
}
