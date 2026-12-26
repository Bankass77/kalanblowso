package ml.kalanblowso.progression.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class ProgressionControllerSecurityTest {

    @Test
    void listDecisionsRequiresAuthentication() throws Exception {
        Method method = ProgressionController.class.getMethod("listDecisions", UUID.class, String.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("isAuthenticated()");
    }
}
