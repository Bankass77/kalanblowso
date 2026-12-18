package ml.kalanblowso.organization.domain.dto;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;

/**
 * DTO de lecture d'un rattachement etablissement <-> groupe scolaire.
 */
public record RattachementGroupeDto(
        Id id,
        Id etablissementId,
        Id groupeScolaireId,
        LocalDate debut,
        LocalDate fin
) {
}
