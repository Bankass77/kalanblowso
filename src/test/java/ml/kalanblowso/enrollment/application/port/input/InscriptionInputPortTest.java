package ml.kalanblowso.enrollment.application.port.input;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import ml.kalanblowso.enrollment.application.command.AssignClassCmd;
import ml.kalanblowso.enrollment.application.port.output.AcademicStructurePort;
import ml.kalanblowso.enrollment.application.port.output.ClassAssignmentRepository;
import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.application.port.output.SchoolYearPort;
import ml.kalanblowso.enrollment.application.port.output.StudentRegistryPort;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import org.junit.jupiter.api.Test;

class InscriptionInputPortTest {

    @Test
    void assignerClasse_refuseQuandCapaciteAtteinte() {
        EnrollmentRepository enrollmentRepository = mock(EnrollmentRepository.class);
        StudentRegistryPort studentRegistryPort = mock(StudentRegistryPort.class);
        SchoolYearPort schoolYearPort = mock(SchoolYearPort.class);
        AcademicStructurePort academicStructurePort = mock(AcademicStructurePort.class);
        ClassAssignmentRepository classAssignmentRepository = mock(ClassAssignmentRepository.class);
        InscriptionInputPort port = new InscriptionInputPort(enrollmentRepository, studentRegistryPort, schoolYearPort, academicStructurePort, classAssignmentRepository);

        UUID enrollmentId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID schoolYearId = UUID.randomUUID();
        Enrollment enrollment = new Enrollment(new EnrollmentId(enrollmentId), UUID.randomUUID(), schoolYearId, EnrollmentStatus.ACTIVE, LocalDate.now());

        when(enrollmentRepository.findById(new EnrollmentId(enrollmentId))).thenReturn(Optional.of(enrollment));
        when(schoolYearPort.estCloturee(schoolYearId)).thenReturn(false);
        when(academicStructurePort.findClassCapacityForUpdate(classId)).thenReturn(Optional.of(new AcademicStructurePort.ClassCapacityInfo(classId, 2)));
        when(classAssignmentRepository.countActiveByClassId(classId)).thenReturn(2L);

        assertThatThrownBy(() -> port.assignerClasse(new AssignClassCmd(enrollmentId, classId)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Capacité");

        verify(classAssignmentRepository, never()).save(any());
        verify(academicStructurePort).findClassCapacityForUpdate(classId); // verrou
    }

    @Test
    void assignerClasse_affecteQuandPlaceDisponible() {
        EnrollmentRepository enrollmentRepository = mock(EnrollmentRepository.class);
        StudentRegistryPort studentRegistryPort = mock(StudentRegistryPort.class);
        SchoolYearPort schoolYearPort = mock(SchoolYearPort.class);
        AcademicStructurePort academicStructurePort = mock(AcademicStructurePort.class);
        ClassAssignmentRepository classAssignmentRepository = mock(ClassAssignmentRepository.class);
        InscriptionInputPort port = new InscriptionInputPort(enrollmentRepository, studentRegistryPort, schoolYearPort, academicStructurePort, classAssignmentRepository);

        UUID enrollmentId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID schoolYearId = UUID.randomUUID();
        Enrollment enrollment = new Enrollment(new EnrollmentId(enrollmentId), UUID.randomUUID(), schoolYearId, EnrollmentStatus.ACTIVE, LocalDate.now());

        when(enrollmentRepository.findById(new EnrollmentId(enrollmentId))).thenReturn(Optional.of(enrollment));
        when(schoolYearPort.estCloturee(schoolYearId)).thenReturn(false);
        when(academicStructurePort.findClassCapacityForUpdate(classId)).thenReturn(Optional.of(new AcademicStructurePort.ClassCapacityInfo(classId, 30)));
        when(classAssignmentRepository.countActiveByClassId(classId)).thenReturn(10L);
        when(classAssignmentRepository.findActiveByEnrollmentId(enrollmentId)).thenReturn(Optional.empty());

        UUID assignmentId = port.assignerClasse(new AssignClassCmd(enrollmentId, classId));

        assertThat(assignmentId).isNotNull();
        verify(classAssignmentRepository).save(any());
    }
}
