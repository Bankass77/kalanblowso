package ml.kalanblowso.enrollment.application.command;

import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;

import java.util.UUID;

/**
 * Commande d'affectation d'une inscription a une classe.
 */
public record AssignClassCmd(
        EnrollmentId enrollmentId,
        UUID schoolClassId
) {
}
