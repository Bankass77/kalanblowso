package ml.kalanblowso.enrollment.application.port.input;

import ml.kalanblowso.enrollment.application.port.output.ClassAssignmentRepository;
import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.domain.model.ClassAssignment;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EnrollmentQueryInputPortTest {

    @Test
    void returnsCurrentClassIdForActiveEnrollment() {
        EnrollmentRepository enrollmentRepository = mock(EnrollmentRepository.class);
        ClassAssignmentRepository classAssignmentRepository = mock(ClassAssignmentRepository.class);
        EnrollmentQueryInputPort port = new EnrollmentQueryInputPort(enrollmentRepository, classAssignmentRepository);

        UUID learnerId = UUID.randomUUID();
        UUID enrollmentId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        when(enrollmentRepository.findActiveByLearnerId(learnerId)).thenReturn(List.of(
                new Enrollment(new EnrollmentId(enrollmentId), learnerId, UUID.randomUUID(), EnrollmentStatus.ACTIVE, LocalDate.now())
        ));
        when(classAssignmentRepository.findActiveByEnrollmentId(enrollmentId)).thenReturn(Optional.of(
                new ClassAssignment(UUID.randomUUID(), enrollmentId, classId, LocalDate.now().minusDays(1), null, true)
        ));

        Optional<UUID> result = port.findCurrentClassIdForLearner(learnerId);

        assertThat(result).contains(classId);
    }

    @Test
    void returnsEmptyWhenNoActiveEnrollment() {
        EnrollmentRepository enrollmentRepository = mock(EnrollmentRepository.class);
        ClassAssignmentRepository classAssignmentRepository = mock(ClassAssignmentRepository.class);
        EnrollmentQueryInputPort port = new EnrollmentQueryInputPort(enrollmentRepository, classAssignmentRepository);
        UUID learnerId = UUID.randomUUID();
        when(enrollmentRepository.findActiveByLearnerId(learnerId)).thenReturn(List.of());

        assertThat(port.findCurrentClassIdForLearner(learnerId)).isEmpty();
    }
}
