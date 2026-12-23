package ml.kalanblowso.progression.adapter.in.web;

import ml.kalanblowso.progression.application.port.in.CreateProgressionCampaignUseCase;
import ml.kalanblowso.progression.application.port.in.RecordProgressionDecisionUseCase;
import ml.kalanblowso.progression.api.ProgressionFacade;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ProgressionControllerTest {

    @Test
    void shouldListDecisionsByCampaignAndLearner() {
        CreateProgressionCampaignUseCase campaignUseCase = mock(CreateProgressionCampaignUseCase.class);
        RecordProgressionDecisionUseCase decisionUseCase = mock(RecordProgressionDecisionUseCase.class);
        ProgressionFacade facade = mock(ProgressionFacade.class);

        ProgressionController controller = new ProgressionController(campaignUseCase, decisionUseCase, facade);

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("GET", "/api/progression-decisions?campaign=" + UUID.randomUUID() + "&learner=L1")));
        try {
            ResponseEntity<?> response = controller.listDecisions(UUID.randomUUID(), "L1");

            assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }
}
