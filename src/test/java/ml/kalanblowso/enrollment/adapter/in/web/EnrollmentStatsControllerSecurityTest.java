package ml.kalanblowso.enrollment.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class EnrollmentStatsControllerSecurityTest {

    @Test
    void statsRequiresAdminOrVieScolaire() throws Exception {
        Method m = EnrollmentStatsController.class.getMethod("countValidatedByClass", UUID.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ADMIN')");
        assertThat(p.value()).contains("hasRole('VIE_SCOLAIRE')");
    }

    @Test
    void pendingStatsRequiresAdminOrVieScolaire() throws Exception {
        Method m = EnrollmentStatsController.class.getMethod("countPendingByClass", UUID.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void sexStatsRequiresAdminOrVieScolaire() throws Exception {
        Method m = EnrollmentStatsController.class.getMethod("countValidatedByClassAndSex", UUID.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ADMIN')");
    }
}
