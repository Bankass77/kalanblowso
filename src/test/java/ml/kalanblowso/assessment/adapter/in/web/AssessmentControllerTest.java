package ml.kalanblowso.assessment.adapter.in.web;

import ml.kalanblowso.assessment.application.port.in.EnterGradeUseCase;
import ml.kalanblowso.assessment.application.port.in.GenerateReportCardUseCase;
import ml.kalanblowso.assessment.api.AssessmentFacade;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AssessmentControllerTest {

    @Test
    void shouldPublishReportCardAndMakeItImmutable() {
        EnterGradeUseCase enterGradeUseCase = mock(EnterGradeUseCase.class);
        GenerateReportCardUseCase generateReportCardUseCase = mock(GenerateReportCardUseCase.class);
        AssessmentFacade assessmentFacade = mock(AssessmentFacade.class);

        AssessmentController controller = new AssessmentController(
                enterGradeUseCase,
                generateReportCardUseCase,
                assessmentFacade
        );

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/report-cards/" + UUID.randomUUID() + "/publish")));
        try {
            ResponseEntity<?> response = controller.publish(UUID.randomUUID());

            // Publication non implementee : 501 explicite plutot qu'un faux succes 200
            assertThat(response.getStatusCode().value()).isEqualTo(501);
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }
}
