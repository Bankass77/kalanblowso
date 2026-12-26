package ml.kalanblowso.communication.adapter.in.web;

import ml.kalanblowso.communication.application.port.in.SendNotificationUseCase;
import ml.kalanblowso.communication.api.CommunicationFacade;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class CommunicationControllerTest {

    @Test
    void shouldListNotificationHistoryWithFiltersForAdmin() {
        SendNotificationUseCase sendNotificationUseCase = mock(SendNotificationUseCase.class);
        CommunicationFacade facade = mock(CommunicationFacade.class);

        CommunicationController controller = new CommunicationController(
                sendNotificationUseCase,
                facade
        );
        var auth = new TestingAuthenticationToken("admin", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("GET", "/api/notifications?recipient=X&channel=email&period=Y")));
        try {
            ResponseEntity<?> response = controller.listNotifications("X", "email", "Y", auth);

            assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void shouldRejectNonAdminListingOtherRecipient() {
        SendNotificationUseCase sendNotificationUseCase = mock(SendNotificationUseCase.class);
        CommunicationFacade facade = mock(CommunicationFacade.class);
        CommunicationController controller = new CommunicationController(sendNotificationUseCase, facade);
        var auth = new TestingAuthenticationToken("user-1", null, List.of(new SimpleGrantedAuthority("ROLE_ELEVE")));

        ResponseEntity<?> response = controller.listNotifications("other-user", null, null, auth);

        assertThat(response.getStatusCode().value()).isEqualTo(403);
    }
}
