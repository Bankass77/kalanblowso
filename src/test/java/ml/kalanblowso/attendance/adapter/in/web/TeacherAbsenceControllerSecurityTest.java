package ml.kalanblowso.attendance.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.UUID;

import ml.kalanblowso.attendance.application.port.in.TeacherAbsenceUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

class TeacherAbsenceControllerSecurityTest {

    @Test
    void listAllRequiresAdmin() throws Exception {
        Method m = TeacherAbsenceController.class.getMethod("listerToutes");
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void listMineRequiresTeacherAndUsesAuthentication() throws Exception {
        Method m = TeacherAbsenceController.class.getMethod("listerLesMiennes", Authentication.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ENSEIGNANT')");
    }

    @Test
    void declareRequiresTeacherOrAdminAndUsesAuthentication() throws Exception {
        Method m = TeacherAbsenceController.class.getMethod("declarer", TeacherAbsenceUseCase.DeclareTeacherAbsenceCmd.class, Authentication.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ENSEIGNANT')");
    }

    @Test
    void deleteRequiresAdmin() throws Exception {
        Method m = TeacherAbsenceController.class.getMethod("supprimer", UUID.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ADMIN')");
    }
}
