package ml.kalanblowso.teaching.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.UUID;

import ml.kalanblowso.teaching.application.command.CreateTimetableCmd;
import ml.kalanblowso.teaching.application.command.MoveTimetableCmd;
import ml.kalanblowso.teaching.application.command.UpdateTimetableCmd;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

class TeachingControllerTimetableSecurityTest {

    @Test
    void createTimetableRequiresAdmin() throws Exception {
        Method method = TeachingController.class.getMethod("createTimetable", UUID.class, CreateTimetableCmd.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("ADMIN");
    }

    @Test
    void updateTimetableRequiresAdmin() throws Exception {
        Method method = TeachingController.class.getMethod("updateTimetable", UUID.class, UpdateTimetableCmd.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("ADMIN");
    }

    @Test
    void deleteTimetableRequiresAdmin() throws Exception {
        Method method = TeachingController.class.getMethod("deleteTimetable", UUID.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("ADMIN");
    }

    @Test
    void cancelTimetableRequiresAdmin() throws Exception {
        Method method = TeachingController.class.getMethod("cancelTimetable", UUID.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("ADMIN");
    }

    @Test
    void reactivateTimetableRequiresAdmin() throws Exception {
        Method method = TeachingController.class.getMethod("reactivateTimetable", UUID.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("ADMIN");
    }

    @Test
    void moveTimetableRequiresAdmin() throws Exception {
        Method method = TeachingController.class.getMethod("moveTimetable", UUID.class, MoveTimetableCmd.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).contains("ADMIN");
    }

    @Test
    void getClassScheduleRequiresAdminOnly() throws Exception {
        Method method = TeachingController.class.getMethod("getClassSchedule", UUID.class, LocalDate.class, LocalDate.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertThat(preAuthorize).isNotNull();
        assertThat(preAuthorize.value()).isEqualTo("hasRole('ADMIN')");
    }
}
