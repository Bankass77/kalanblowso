package ml.kalanblowso.communication.adapter.in.web;

import ml.kalanblowso.communication.application.port.in.SendNotificationUseCase;
import ml.kalanblowso.communication.api.CommunicationFacade;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class CommunicationControllerTest {

    @Test
    void shouldListNotificationHistoryWithFilters() {
        SendNotificationUseCase sendNotificationUseCase = mock(SendNotificationUseCase.class);
        CommunicationFacade facade = mock(CommunicationFacade.class);

        CommunicationController controller = new CommunicationController(
                sendNotificationUseCase,
                facade
        );

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("GET", "/api/notifications?recipient=X&channel=email&period=Y")));
        try {
            ResponseEntity<?> response = controller.listNotifications("X", "email", "Y");

            assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }
}
