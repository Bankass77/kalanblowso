package ml.kalanblowso.enrollment.application.port.output;

import ml.kalanblowso.enrollment.domain.model.ClassAssignment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClassAssignmentRepository {
    Optional<ClassAssignment> findActiveByEnrollmentId(UUID enrollmentId);
    void save(ClassAssignment assignment);
    List<ClassEnrollmentCount> countActiveValidatedBySchoolYear(UUID schoolYearId);
    List<ClassEnrollmentCount> countBySchoolYearAndStatus(UUID schoolYearId, ml.kalanblowso.enrollment.domain.model.EnrollmentStatus status);
    long countActiveByClassId(UUID classId);
    List<ClassEnrollmentSexCount> countActiveValidatedBySchoolYearGroupedBySex(UUID schoolYearId);

    record ClassEnrollmentCount(UUID classId, long total) {}
    record ClassEnrollmentSexCount(UUID classId, String sex, long total) {}
}
