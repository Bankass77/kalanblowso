package ml.kalanblowso.enrollment.application.port.input;

import ml.kalanblowso.enrollment.application.port.output.ClassAssignmentRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnrollmentQueryUseCase {
    Optional<UUID> findCurrentClassIdForLearner(UUID learnerId);
    List<ClassAssignmentRepository.ClassEnrollmentCount> countValidatedByClass(UUID schoolYearId);
    List<ClassAssignmentRepository.ClassEnrollmentCount> countPendingByClass(UUID schoolYearId);
    List<ClassAssignmentRepository.ClassEnrollmentSexCount> countValidatedByClassAndSex(UUID schoolYearId);
}
