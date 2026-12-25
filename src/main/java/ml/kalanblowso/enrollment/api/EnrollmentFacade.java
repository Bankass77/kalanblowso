package ml.kalanblowso.enrollment.api;

import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;

import java.util.Optional;
import java.util.UUID;

/**
 * Facade publique du module enrollment.
 */
public interface EnrollmentFacade {
    Optional<EnrollmentView> findValidatedEnrollment(EnrollmentId id);
    Optional<UUID> findCurrentClassIdForLearner(UUID learnerId);
}
