package ml.kalanblowso.attendance.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

import ml.kalanblowso.attendance.application.port.in.AbsenceUseCase;

class AbsenceControllerSecurityTest {

    @Test
    void listerAbsencesRequiresStaffRole() throws Exception {
        Method method = AbsenceController.class.getMethod("listerAbsences");
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ADMIN')");
        assertThat(preAuthorize.value()).contains("hasRole('ENSEIGNANT')");
        assertThat(preAuthorize.value()).doesNotContain("isAuthenticated()");
    }

    @Test
    void creerAbsenceRequiresTeacherOrAdmin() throws Exception {
        Method method = AbsenceController.class.getMethod("creerAbsence", AbsenceUseCase.CreerAbsenceCmd.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("hasRole('ADMIN')");
        assertThat(preAuthorize.value()).contains("hasRole('ENSEIGNANT')");
        assertThat(preAuthorize.value()).contains("hasRole('VIE_SCOLAIRE')");
    }
}
