package ml.kalanblowso.organization.domain.dto;

import ml.kalanblowso.organization.domain.vo.Id;

import java.time.LocalDate;

/**
 * DTO de lecture d'un rattachement geographique etablissement <-> commune.
 */
public record RattachementGeographiqueEtablissementDto(
        Id id,
        Id etablissementId,
        Id communeId,
        LocalDate debut,
        LocalDate fin
) {
}
