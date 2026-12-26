package ml.kalanblowso.attendance.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class AttendanceControllerSecurityTest {

    @Test
    void recordPresenceRequiresTeacherOrAdmin() throws Exception {
        Method method = AttendanceController.class.getMethod("recordPresence", UUID.class, String.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ADMIN')");
        assertThat(preAuthorize.value()).contains("hasRole('ENSEIGNANT')");
    }

    @Test
    void findAttendanceRequiresAuthentication() throws Exception {
        Method method = AttendanceController.class.getMethod("findAttendance", String.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("isAuthenticated()");
    }
}
