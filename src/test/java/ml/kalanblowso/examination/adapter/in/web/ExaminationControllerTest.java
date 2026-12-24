package ml.kalanblowso.examination.adapter.in.web;

import ml.kalanblowso.examination.application.port.in.CreateExamCampaignUseCase;
import ml.kalanblowso.examination.application.port.in.ImportExamResultsUseCase;
import ml.kalanblowso.examination.api.ExaminationFacade;
import ml.kalanblowso.examination.api.ExamResultView;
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

        UUID campaignId = UUID.randomUUID();
        when(facade.findResults(any())).thenReturn(java.util.Optional.of(java.util.List.of(
                new ExamResultView(campaignId.toString(), "L1", "MATH-001", 14.5),
                new ExamResultView(campaignId.toString(), "L2", "MATH-001", 11.0))));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("GET", "/api/exam-results?campaign=" + campaignId + "&learner=L1")));
        try {
            ResponseEntity<?> response = controller.listResults(campaignId, "L1");

            assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
            assertThat(response.getBody()).isInstanceOf(java.util.List.class);
            // Seul le resultat de l'apprenant demande est expose
            assertThat((java.util.List<?>) response.getBody()).hasSize(1);
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }
}
