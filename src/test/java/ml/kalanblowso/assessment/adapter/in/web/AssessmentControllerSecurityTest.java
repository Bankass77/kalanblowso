package ml.kalanblowso.assessment.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class AssessmentControllerSecurityTest {

    @Test
    void getReportCardRequiresAuthenticatedRole() throws Exception {
        Method method = AssessmentController.class.getMethod("getReportCard", UUID.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
    }

    @Test
    void publishReportCardRequiresTeacherOnly() throws Exception {
        Method method = AssessmentController.class.getMethod("publish", UUID.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ENSEIGNANT')");
        assertThat(preAuthorize.value()).doesNotContain("ADMIN");
    }
}
