package ml.kalanblowso.educationreference.domain.dto;

import ml.kalanblowso.educationreference.domain.vo.ReferenceId;

/**
 * DTO de transfert pour un niveau scolaire.
 */
public record StudyLevelDto(
        ReferenceId id,
        String libelle,
        int ordre,
        boolean actif
) {
}
