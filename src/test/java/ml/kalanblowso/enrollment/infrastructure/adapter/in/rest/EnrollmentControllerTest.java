package ml.kalanblowso.enrollment.infrastructure.adapter.in.rest;

import ml.kalanblowso.enrollment.application.command.CreateEnrollmentCmd;
import ml.kalanblowso.enrollment.application.port.input.EnrollmentQueryUseCase;
import ml.kalanblowso.enrollment.application.port.input.InscriptionInputPort;
import ml.kalanblowso.enrollment.application.port.output.EnrollmentRepository;
import ml.kalanblowso.enrollment.application.usecases.ValidateEnrollmentUseCase;
import ml.kalanblowso.enrollment.application.usecases.TransferStudentUseCase;
import ml.kalanblowso.enrollment.domain.model.DuplicateActiveEnrollmentException;
import ml.kalanblowso.enrollment.domain.model.Enrollment;
import ml.kalanblowso.enrollment.domain.model.EnrollmentStatus;
import ml.kalanblowso.enrollment.domain.vo.EnrollmentId;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.URI;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EnrollmentControllerTest {

    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID LEARNER_ID = UUID.randomUUID();
    private static final UUID YEAR_ID = UUID.randomUUID();

    private final InscriptionInputPort inscriptionUseCase = mock(InscriptionInputPort.class);
    private final ValidateEnrollmentUseCase validateUseCase = mock(ValidateEnrollmentUseCase.class);
    private final TransferStudentUseCase transferUseCase = mock(TransferStudentUseCase.class);
    private final EnrollmentRepository repository = mock(EnrollmentRepository.class);
    private final EnrollmentQueryUseCase enrollmentQueryUseCase = mock(EnrollmentQueryUseCase.class);
    private final EnrollmentAdapter adapter = new EnrollmentAdapter(
            inscriptionUseCase, validateUseCase, transferUseCase, repository, enrollmentQueryUseCase);

    @Test
    void shouldRejectSecondActiveEnrollmentForSameLearner() {
        // given inscription en double active
        when(inscriptionUseCase.inscrire(any(CreateEnrollmentCmd.class)))
                .thenThrow(new DuplicateActiveEnrollmentException(
                        "Une inscription active existe deja pour cet apprenant dans cette annee scolaire"));

        // when POST /api/enrollments
        var response = adapter.inscrire(new CreateEnrollmentCmd(LEARNER_ID, YEAR_ID));

        // then 409 Conflict (unicite cote serveur)
        assertThat(response.getStatusCode().value()).isEqualTo(409);
    }

    @Test
    void shouldCreateEnrollmentAndReturn201WhenNoActiveDuplicate() {
        // given aucune inscription active pour ce couple
        when(inscriptionUseCase.inscrire(any(CreateEnrollmentCmd.class))).thenReturn(new EnrollmentId(ID));

        // when POST /api/{version}/enrollments
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/enrollments")));
        try {
            var response = adapter.inscrire(new CreateEnrollmentCmd(LEARNER_ID, YEAR_ID));

            // then 201 avec Location
            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/enrollments/" + ID));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void shouldGetValidatedEnrollmentById() {
        // given une inscription existante
        Enrollment e = new Enrollment(new EnrollmentId(ID), LEARNER_ID, YEAR_ID,
                EnrollmentStatus.ACTIVE, LocalDate.of(2025, 9, 1));
        when(repository.findById(new EnrollmentId(ID))).thenReturn(Optional.of(e));

        // when GET /api/enrollments/{id}
        var response = adapter.getValidatedEnrollment(ID.toString());

        // then 200 avec la vue
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().id()).isEqualTo(new EnrollmentId(ID));
    }

    @Test
    void shouldReturn404WhenEnrollmentUnknown() {
        when(repository.findById(any(EnrollmentId.class))).thenReturn(Optional.empty());

        var response = adapter.getValidatedEnrollment(ID.toString());

        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }
}
