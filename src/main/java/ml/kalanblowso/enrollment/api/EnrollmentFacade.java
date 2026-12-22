package ml.kalanblowso.enrollment.api;

import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;

import java.util.Optional;

/**
 * Facade publique du module enrollment.
 */
public interface EnrollmentFacade {
    Optional<EnrollmentView> findValidatedEnrollment(EnrollmentId id);
}
