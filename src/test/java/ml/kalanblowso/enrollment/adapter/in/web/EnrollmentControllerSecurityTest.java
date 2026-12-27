package ml.kalanblowso.enrollment.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.UUID;

import ml.kalanblowso.enrollment.application.command.CreateEnrollmentCmd;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class EnrollmentControllerSecurityTest {

    @Test
    void createDossierRequiresAdmin() throws Exception {
        Method m = EnrollmentController.class.getMethod("creerDossier", CreateEnrollmentCmd.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void validateRequiresAdmin() throws Exception {
        Method m = EnrollmentController.class.getMethod("valider", UUID.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void assignClassRequiresAdmin() throws Exception {
        Method m = EnrollmentController.class.getMethod("assignerClasse", UUID.class, java.util.Map.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void cancelRequiresAdmin() throws Exception {
        Method m = EnrollmentController.class.getMethod("annuler", UUID.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ADMIN')");
    }
}
