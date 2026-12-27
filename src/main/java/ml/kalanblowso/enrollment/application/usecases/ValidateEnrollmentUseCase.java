package ml.kalanblowso.enrollment.application.usecases;

import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;

/**
 * Cas d'usage de validation d'inscription.
 */
public interface ValidateEnrollmentUseCase {
    void valider(EnrollmentId id);
    void annuler(EnrollmentId id);
}
