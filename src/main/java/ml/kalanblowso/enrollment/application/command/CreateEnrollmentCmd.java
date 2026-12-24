package ml.kalanblowso.enrollment.application.command;

import java.util.UUID;

/**
 * Commande d'inscription d'un apprenant pour une annee scolaire.
 */
public record CreateEnrollmentCmd(
        UUID learnerId,
        UUID schoolYearId
) {
}
