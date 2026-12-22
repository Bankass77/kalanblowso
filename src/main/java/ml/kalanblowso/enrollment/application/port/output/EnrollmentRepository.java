package ml.kalanblowso.enrollment.application.port.output;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository {
    Optional<Enrollment> findById(EnrollmentId id);
    List<Enrollment> findActiveByLearnerAndYear(UUID learnerId, UUID schoolYearId);
    void save(Enrollment enrollment);
}
