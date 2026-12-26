package ml.kalanblowso.identityaccess.adapter.in.web.bff;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class BffHomeControllerSecurityTest {

    @Test
    void timetableHasPreAuthorizeAnnotation() throws Exception {
        Method method = BffHomeController.class.getMethod(
                "timetable", UUID.class, LocalDate.class, HttpServletRequest.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).isNotEmpty();
    }

    @Test
    void timetablePreAuthorizeRequiresAuthentication() throws Exception {
        Method method = BffHomeController.class.getMethod(
                "timetable", UUID.class, LocalDate.class, HttpServletRequest.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("isAuthenticated");
    }

    @Test
    void absencesPreAuthorizeRequiresAuthentication() throws Exception {
        Method method = BffHomeController.class.getMethod(
                "absences", UUID.class, HttpServletRequest.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("isAuthenticated");
    }
}
