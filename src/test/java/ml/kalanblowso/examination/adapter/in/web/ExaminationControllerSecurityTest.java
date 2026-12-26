package ml.kalanblowso.examination.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class ExaminationControllerSecurityTest {

    @Test
    void listResultsRequiresAuthentication() throws Exception {
        Method method = ExaminationController.class.getMethod("listResults", UUID.class, String.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("isAuthenticated()");
    }
}
