package ml.kalanblowso.teaching.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;

import ml.kalanblowso.teaching.domain.vo.TeacherId;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class TeachingControllerSecurityTest {

    @Test
    void timetablesRequiresAuthentication() throws Exception {
        Method method = TeachingController.class.getMethod("timetablesForClass", String.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("isAuthenticated()");
    }

    @Test
    void getTeacherRequiresAuthentication() throws Exception {
        Method method = TeachingController.class.getMethod("getTeacher", TeacherId.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("isAuthenticated()");
    }
}
