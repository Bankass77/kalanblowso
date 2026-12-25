package ml.kalanblowso.enrollment.application.port.output;

import ml.kalanblowso.enrollment.domain.model.ClassAssignment;

import java.util.Optional;
import java.util.UUID;

public interface ClassAssignmentRepository {
    Optional<ClassAssignment> findActiveByEnrollmentId(UUID enrollmentId);
    void save(ClassAssignment assignment);
}
