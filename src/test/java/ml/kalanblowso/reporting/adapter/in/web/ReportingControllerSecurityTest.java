package ml.kalanblowso.reporting.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;

import ml.kalanblowso.reporting.application.command.ExportReportCmd;
import ml.kalanblowso.reporting.application.command.GenerateDashboardCmd;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class ReportingControllerSecurityTest {

    @Test
    void establishmentDashboardRequiresAdmin() throws Exception {
        Method method = ReportingController.class.getMethod("getEstablishmentDashboard", String.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void groupDashboardRequiresAdmin() throws Exception {
        Method method = ReportingController.class.getMethod("getGroupDashboard", String.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void authorityDashboardRequiresAdmin() throws Exception {
        Method method = ReportingController.class.getMethod("getAuthorityDashboard", String.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void generateRequiresAdmin() throws Exception {
        Method method = ReportingController.class.getMethod("generate", GenerateDashboardCmd.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void exportRequiresAdmin() throws Exception {
        Method method = ReportingController.class.getMethod("export", ExportReportCmd.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ADMIN')");
    }
}
