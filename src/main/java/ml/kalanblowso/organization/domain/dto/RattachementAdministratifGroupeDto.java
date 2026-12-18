package ml.kalanblowso.organization.domain.dto;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;

/**
 * DTO de lecture d'un rattachement administratif groupe scolaire <-> structure administrative.
 */
public record RattachementAdministratifGroupeDto(
        Id id,
        Id groupeScolaireId,
        Id structureAdministrativeId,
        LocalDate debut,
        LocalDate fin
) {
}
