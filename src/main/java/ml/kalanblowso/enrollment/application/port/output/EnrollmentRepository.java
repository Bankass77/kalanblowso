package ml.kalanblowso.enrollment.application.port.output;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;

public interface EnrollmentRepository {
    Optional<Enrollment> findById(EnrollmentId id);
    List<Enrollment> findActiveByLearnerAndYear(UUID learnerId, UUID schoolYearId);
    List<Enrollment> findActiveByLearnerId(UUID learnerId);
    List<Enrollment> findBySchoolYear(UUID schoolYearId);
    List<Enrollment> findBySchoolYearAndStatus(UUID schoolYearId, ml.kalanblowso.enrollment.domain.model.EnrollmentStatus status);
    void save(Enrollment enrollment);
}
