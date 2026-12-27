package ml.kalanblowso.enrollment.application.port.input;

import ml.kalanblowso.enrollment.application.port.output.ClassAssignmentRepository;
import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class EnrollmentQueryInputPort implements EnrollmentQueryUseCase {

    private final EnrollmentRepository enrollmentRepository;
    private final ClassAssignmentRepository classAssignmentRepository;

    public EnrollmentQueryInputPort(EnrollmentRepository enrollmentRepository,
                                     ClassAssignmentRepository classAssignmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.classAssignmentRepository = classAssignmentRepository;
    }

    @Override
    public Optional<UUID> findCurrentClassIdForLearner(UUID learnerId) {
        return enrollmentRepository.findActiveByLearnerId(learnerId).stream()
                .findFirst()
                .map(Enrollment::id)
                .flatMap(enrollmentId -> classAssignmentRepository.findActiveByEnrollmentId(enrollmentId.getId()))
                .map(assignment -> assignment.schoolClassId());
    }

    @Override
    public java.util.List<ml.kalanblowso.enrollment.application.port.output.ClassAssignmentRepository.ClassEnrollmentCount> countValidatedByClass(UUID schoolYearId) {
        return classAssignmentRepository.countActiveValidatedBySchoolYear(schoolYearId);
    }

    @Override
    public java.util.List<ml.kalanblowso.enrollment.application.port.output.ClassAssignmentRepository.ClassEnrollmentCount> countPendingByClass(UUID schoolYearId) {
        return classAssignmentRepository.countBySchoolYearAndStatus(schoolYearId, ml.kalanblowso.enrollment.domain.model.EnrollmentStatus.PENDING);
    }

    @Override
    public java.util.List<ml.kalanblowso.enrollment.application.port.output.ClassAssignmentRepository.ClassEnrollmentSexCount> countValidatedByClassAndSex(UUID schoolYearId) {
        return classAssignmentRepository.countActiveValidatedBySchoolYearGroupedBySex(schoolYearId);
    }
}
