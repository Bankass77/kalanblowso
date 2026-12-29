package ml.kalanblowso.communication.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class CommunicationControllerSecurityTest {

    @Test
    void sendNotificationRequiresAuthentication() throws Exception {
        Method method = CommunicationController.class.getMethod("sendNotification", String.class, String.class, String.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("isAuthenticated()");
    }

    @Test
    void listNotificationsRequiresAuthentication() throws Exception {
        Method method = CommunicationController.class.getMethod("listNotifications", String.class, String.class, String.class, org.springframework.security.core.Authentication.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("isAuthenticated()");
    }
}
