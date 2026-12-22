package ml.kalanblowso.enrollment.application.command;

import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;

import java.util.UUID;

/**
 * Commande d'inscription d'un apprenant pour une annee scolaire.
 */
public record CreateEnrollmentCmd(
        UUID learnerId,
        UUID schoolYearId
) {
}
