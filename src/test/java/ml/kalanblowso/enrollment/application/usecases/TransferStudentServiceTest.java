package ml.kalanblowso.enrollment.application.usecases;

import ml.kalanblowso.enrollment.application.command.TransferStudentCmd;
import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.application.port.input.TransferStudentInputPort;
import ml.kalanblowso.enrollment.application.usecases.TransferStudentUseCase;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatcher;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferStudentServiceTest {

    private static final UUID ENROLLMENT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID LEARNER_ID = UUID.randomUUID();
    private static final UUID YEAR_ID = UUID.randomUUID();
    private static final UUID ORIGINE_ETABLISSEMENT_ID = UUID.randomUUID();
    private static final UUID DEST_ETABLISSEMENT_ID = UUID.randomUUID();

    @Mock
    private EnrollmentRepository repository;

    @InjectMocks
    private TransferStudentInputPort service;

    @Test
    void shouldTransferEnrollmentAndMarkTransferred() {
        // given inscription active
        Enrollment inscription = new Enrollment(
                new EnrollmentId(ENROLLMENT_ID), LEARNER_ID, YEAR_ID,
                EnrollmentStatus.ACTIVE, LocalDate.of(2025, 9, 1)
        );
        when(repository.findById(new EnrollmentId(ENROLLMENT_ID))).thenReturn(Optional.of(inscription));

        // when transfert vers un autre etablissement
        TransferStudentCmd cmd = new TransferStudentCmd(
                new EnrollmentId(ENROLLMENT_ID), ORIGINE_ETABLISSEMENT_ID, DEST_ETABLISSEMENT_ID, "demande de la famille"
        );
        service.transferer(cmd);

        // then inscription marquee TRANSFEREE et persistue
        verify(repository).save(argThat((ArgumentMatcher<Enrollment>) e ->
                e.statut() == EnrollmentStatus.TRANSFERRED
                        && e.id().equals(new EnrollmentId(ENROLLMENT_ID))
        ));
        assertThat(inscription.statut()).isEqualTo(EnrollmentStatus.ACTIVE); // immutabilite du domaine
    }
}
