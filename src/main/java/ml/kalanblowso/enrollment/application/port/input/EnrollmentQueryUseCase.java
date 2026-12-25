package ml.kalanblowso.enrollment.application.port.input;

import java.util.Optional;
import java.util.UUID;

public interface EnrollmentQueryUseCase {
    Optional<UUID> findCurrentClassIdForLearner(UUID learnerId);
}
