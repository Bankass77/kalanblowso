package ml.kalanblowso.enrollment.application.usecases;

import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.application.port.output.SchoolYearPort;
import ml.kalanblowso.enrollment.application.port.output.StudentRegistryPort;
import ml.kalanblowso.enrollment.application.port.input.ValidateEnrollmentInputPort;
import ml.kalanblowso.enrollment.application.usecases.ValidateEnrollmentUseCase;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidateEnrollmentServiceTest {

    private static final UUID ENROLLMENT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID LEARNER_ID = UUID.randomUUID();
    private static final UUID YEAR_ID = UUID.randomUUID();

    @Mock
    private EnrollmentRepository repository;

    @Mock
    private SchoolYearPort schoolYearPort;

    @Mock
    private StudentRegistryPort studentRegistryPort;

    @InjectMocks
    private ValidateEnrollmentInputPort service;

    @Test
    void shouldRejectEnrollmentForClosedYear() {
        // given inscription active mais annee scolaire fermee
        Enrollment inscription = new Enrollment(
                new EnrollmentId(ENROLLMENT_ID), LEARNER_ID, YEAR_ID,
                EnrollmentStatus.ACTIVE, LocalDate.of(2025, 9, 1)
        );
        when(repository.findById(new EnrollmentId(ENROLLMENT_ID))).thenReturn(Optional.of(inscription));
        when(studentRegistryPort.learnerExiste(LEARNER_ID)).thenReturn(true);
        when(schoolYearPort.estCloturee(YEAR_ID)).thenReturn(true);

        // when valider l'inscription
        // then refus (annee fermee, editions bloquees), aucune modification persistee
        assertThatThrownBy(() -> service.valider(new EnrollmentId(ENROLLMENT_ID)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("fermee");

        verify(repository, never()).save(any());
    }
}
