package ml.kalanblowso.attendance.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.util.UUID;

import ml.kalanblowso.attendance.application.port.in.TeacherAbsenceUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class TeacherAbsenceControllerSecurityTest {

    @Test
    void listAllRequiresAdmin() throws Exception {
        Method m = TeacherAbsenceController.class.getMethod("listerToutes");
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ADMIN')");
    }

    @Test
    void listMineRequiresTeacher() throws Exception {
        Method m = TeacherAbsenceController.class.getMethod("listerLesMiennes", UUID.class);
        PreAuthorize p = m.getAnnotation(PreAuthorize.class);
        assertThat(p).isNotNull();
        assertThat(p.value()).contains("hasRole('ENSEIGNANT')");
    }

    @Test
    void declareRequiresTeacherOrAdmin() throws Exception {
        Method m = TeacherAbsenceController.class.getMethod("declarer", TeacherAbsenceUseCase.DeclareTeacherAbsenceCmd.class);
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
