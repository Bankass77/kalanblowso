package ml.kalanblowso.teaching.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.UUID;

import ml.kalanblowso.teaching.domain.vo.TeacherId;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class TeachingControllerSecurityTest {

    @Test
    void getClassScheduleRequiresAdminOnly() throws Exception {
        Method method = TeachingController.class.getMethod("getClassSchedule", UUID.class, LocalDate.class, LocalDate.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).isEqualTo("hasRole('ADMIN')");
    }

    @Test
    void getTeacherRequiresAuthentication() throws Exception {
        Method method = TeachingController.class.getMethod("getTeacher", TeacherId.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("isAuthenticated()");
    }
}
