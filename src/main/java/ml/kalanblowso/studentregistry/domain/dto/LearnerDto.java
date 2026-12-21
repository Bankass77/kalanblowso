package ml.kalanblowso.studentregistry.domain.dto;

import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

/**
 * DTO de transfert pour un apprenant.
 */
public record LearnerDto(
        LearnerId id,
        String matricule,
        boolean actif
) {
}
