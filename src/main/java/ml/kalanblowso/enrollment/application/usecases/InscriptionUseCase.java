package ml.kalanblowso.enrollment.application.usecases;

import ml.kalanblowso.enrollment.application.command.CreateEnrollmentCmd;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;

/**
 * Cas d'usage d'inscription d'un apprenant.
 */
public interface InscriptionUseCase {
    EnrollmentId inscrire(CreateEnrollmentCmd cmd);
    EnrollmentId creerDossier(CreateEnrollmentCmd cmd);
}
