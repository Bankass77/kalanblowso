package ml.kalanblowso.enrollment.application.command;

import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;

import java.util.UUID;

/**
 * Commande de transfert d'une inscription vers un autre etablissement.
 */
public record TransferStudentCmd(
        EnrollmentId enrollmentId,
        UUID etablissementOrigineId,
        UUID etablissementDestinationId,
        String motif
) {
}
