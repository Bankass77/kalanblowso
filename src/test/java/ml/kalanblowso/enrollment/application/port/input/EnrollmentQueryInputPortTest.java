package ml.kalanblowso.enrollment.application.port.input;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.UUID;

import ml.kalanblowso.enrollment.application.port.output.ClassAssignmentRepository;
import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import org.junit.jupiter.api.Test;

class EnrollmentQueryInputPortTest {

    @Test
    void countValidatedByClass_delegatesToRepositoryActiveOnly() {
        EnrollmentRepository enrollmentRepository = mock(EnrollmentRepository.class);
        ClassAssignmentRepository classAssignmentRepository = mock(ClassAssignmentRepository.class);
        EnrollmentQueryInputPort port = new EnrollmentQueryInputPort(enrollmentRepository, classAssignmentRepository);

        UUID schoolYearId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        when(classAssignmentRepository.countActiveValidatedBySchoolYear(schoolYearId))
                .thenReturn(List.of(new ClassAssignmentRepository.ClassEnrollmentCount(classId, 12)));

        var result = port.countValidatedByClass(schoolYearId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).classId()).isEqualTo(classId);
        assertThat(result.get(0).total()).isEqualTo(12);
        verify(classAssignmentRepository).countActiveValidatedBySchoolYear(schoolYearId);
        verify(classAssignmentRepository, never()).countBySchoolYearAndStatus(any(), eq(EnrollmentStatus.PENDING));
    }

    @Test
    void countPendingByClass_usesPendingStatusOnly() {
        EnrollmentRepository enrollmentRepository = mock(EnrollmentRepository.class);
        ClassAssignmentRepository classAssignmentRepository = mock(ClassAssignmentRepository.class);
        EnrollmentQueryInputPort port = new EnrollmentQueryInputPort(enrollmentRepository, classAssignmentRepository);

        UUID schoolYearId = UUID.randomUUID();
        when(classAssignmentRepository.countBySchoolYearAndStatus(schoolYearId, EnrollmentStatus.PENDING))
                .thenReturn(List.of());

        var result = port.countPendingByClass(schoolYearId);

        assertThat(result).isEmpty();
        verify(classAssignmentRepository).countBySchoolYearAndStatus(schoolYearId, EnrollmentStatus.PENDING);
    }
}
