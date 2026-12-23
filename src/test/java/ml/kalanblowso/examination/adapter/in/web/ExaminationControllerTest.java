package ml.kalanblowso.examination.adapter.in.web;

import ml.kalanblowso.examination.application.port.in.CreateExamCampaignUseCase;
import ml.kalanblowso.examination.application.port.in.ImportExamResultsUseCase;
import ml.kalanblowso.examination.api.ExaminationFacade;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ExaminationControllerTest {

    @Test
    void shouldListResultsByCampaignAndLearner() {
        CreateExamCampaignUseCase campaignUseCase = mock(CreateExamCampaignUseCase.class);
        ImportExamResultsUseCase resultUseCase = mock(ImportExamResultsUseCase.class);
        ExaminationFacade facade = mock(ExaminationFacade.class);

        ExaminationController controller = new ExaminationController(
                campaignUseCase,
                resultUseCase,
                facade
        );

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("GET", "/api/exam-results?campaign=" + UUID.randomUUID() + "&learner=L1")));
        try {
            ResponseEntity<?> response = controller.listResults(UUID.randomUUID(), "L1");

            assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }
}
