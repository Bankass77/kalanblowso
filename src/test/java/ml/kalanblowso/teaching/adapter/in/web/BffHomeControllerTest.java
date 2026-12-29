package ml.kalanblowso.teaching.adapter.in.web;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.academicstructure.api.CurrentAccountIdResolver;
import ml.kalanblowso.attendance.api.AttendanceFacade;
import ml.kalanblowso.enrollment.api.EnrollmentFacade;
import ml.kalanblowso.identityaccess.api.AccountAccessGuard;
import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterApi;
import ml.kalanblowso.schoolyear.api.SchoolYearFacade;
import ml.kalanblowso.teaching.api.TeachingFacade;
import ml.kalanblowso.teaching.api.TimetableSlotView;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BffHomeControllerTest {

    @Test
    void returnsDayScheduleForLinkedLearner() throws Exception {
        AccountAccessGuard guard = mock(AccountAccessGuard.class);
        EnrollmentFacade enrollmentFacade = mock(EnrollmentFacade.class);
        TeachingFacade teachingFacade = mock(TeachingFacade.class);
        AttendanceFacade attendanceFacade = mock(AttendanceFacade.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BffHomeController(guard, enrollmentFacade, teachingFacade, attendanceFacade, mock(AcademicStructureFacade.class), mock(SchoolYearFacade.class), mock(EstablishmentPerimeterApi.class), mock(CurrentAccountIdResolver.class), mock(JdbcTemplate.class))).build();

        UUID accountId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2026, 9, 1);
        when(enrollmentFacade.findCurrentClassIdForLearner(learnerId)).thenReturn(Optional.of(classId));
        when(teachingFacade.getDaySchedule(classId, day)).thenReturn(List.of(
                new TimetableSlotView(UUID.randomUUID(), LocalTime.of(8,0), LocalTime.of(9,0), UUID.randomUUID(), "S1", "PLANNED", null)
        ));

        mvc.perform(get("/bff/home/timetable")
                        .param("learnerId", learnerId.toString())
                        .param("date", "2026-09-01")
                        .sessionAttr("bff.sub", accountId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].roomId").value("S1"))
                .andExpect(jsonPath("$[0].status").value("PLANNED"));

        verify(guard).assertCanReadLearner(accountId.toString(), learnerId);
    }

    @Test
    void returnsEmptyListWhenNoClass() throws Exception {
        AccountAccessGuard guard = mock(AccountAccessGuard.class);
        EnrollmentFacade enrollmentFacade = mock(EnrollmentFacade.class);
        TeachingFacade teachingFacade = mock(TeachingFacade.class);
        AttendanceFacade attendanceFacade = mock(AttendanceFacade.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BffHomeController(guard, enrollmentFacade, teachingFacade, attendanceFacade, mock(AcademicStructureFacade.class), mock(SchoolYearFacade.class), mock(EstablishmentPerimeterApi.class), mock(CurrentAccountIdResolver.class), mock(JdbcTemplate.class))).build();

        UUID accountId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        when(enrollmentFacade.findCurrentClassIdForLearner(learnerId)).thenReturn(Optional.empty());

        mvc.perform(get("/bff/home/timetable")
                        .param("learnerId", learnerId.toString())
                        .param("date", "2026-09-01")
                        .sessionAttr("bff.sub", accountId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verifyNoInteractions(teachingFacade);
    }

    @Test
    void returns401WhenNoSubject() throws Exception {
        AccountAccessGuard guard = mock(AccountAccessGuard.class);
        EnrollmentFacade enrollmentFacade = mock(EnrollmentFacade.class);
        TeachingFacade teachingFacade = mock(TeachingFacade.class);
        AttendanceFacade attendanceFacade = mock(AttendanceFacade.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BffHomeController(guard, enrollmentFacade, teachingFacade, attendanceFacade, mock(AcademicStructureFacade.class), mock(SchoolYearFacade.class), mock(EstablishmentPerimeterApi.class), mock(CurrentAccountIdResolver.class), mock(JdbcTemplate.class))).build();

        mvc.perform(get("/bff/home/timetable")
                        .param("learnerId", UUID.randomUUID().toString())
                        .param("date", "2026-09-01"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void returns403WhenAccessDenied() throws Exception {
        AccountAccessGuard guard = mock(AccountAccessGuard.class);
        EnrollmentFacade enrollmentFacade = mock(EnrollmentFacade.class);
        TeachingFacade teachingFacade = mock(TeachingFacade.class);
        AttendanceFacade attendanceFacade = mock(AttendanceFacade.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BffHomeController(guard, enrollmentFacade, teachingFacade, attendanceFacade, mock(AcademicStructureFacade.class), mock(SchoolYearFacade.class), mock(EstablishmentPerimeterApi.class), mock(CurrentAccountIdResolver.class), mock(JdbcTemplate.class))).build();

        UUID accountId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        doThrow(new SecurityException("Acces refuse")).when(guard).assertCanReadLearner(accountId.toString(), learnerId);

        mvc.perform(get("/bff/home/timetable")
                        .param("learnerId", learnerId.toString())
                        .param("date", "2026-09-01")
                        .sessionAttr("bff.sub", accountId.toString()))
                .andExpect(status().isForbidden());
    }

    @Test
    void returns401WhenGuardRejectsSubject() throws Exception {
        AccountAccessGuard guard = mock(AccountAccessGuard.class);
        EnrollmentFacade enrollmentFacade = mock(EnrollmentFacade.class);
        TeachingFacade teachingFacade = mock(TeachingFacade.class);
        AttendanceFacade attendanceFacade = mock(AttendanceFacade.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BffHomeController(guard, enrollmentFacade, teachingFacade, attendanceFacade, mock(AcademicStructureFacade.class), mock(SchoolYearFacade.class), mock(EstablishmentPerimeterApi.class), mock(CurrentAccountIdResolver.class), mock(JdbcTemplate.class))).build();

        UUID accountId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        doThrow(new SecurityException("Compte introuvable")).when(guard).assertCanReadLearner(accountId.toString(), learnerId);

        mvc.perform(get("/bff/home/timetable")
                        .param("learnerId", learnerId.toString())
                        .param("date", "2026-09-01")
                        .sessionAttr("bff.sub", accountId.toString()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void returns404WhenLearnerOutsideEstablishment() throws Exception {
        AccountAccessGuard guard = mock(AccountAccessGuard.class);
        EnrollmentFacade enrollmentFacade = mock(EnrollmentFacade.class);
        TeachingFacade teachingFacade = mock(TeachingFacade.class);
        AttendanceFacade attendanceFacade = mock(AttendanceFacade.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BffHomeController(guard, enrollmentFacade, teachingFacade, attendanceFacade, mock(AcademicStructureFacade.class), mock(SchoolYearFacade.class), mock(EstablishmentPerimeterApi.class), mock(CurrentAccountIdResolver.class), mock(JdbcTemplate.class))).build();

        UUID accountId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        doThrow(new ml.kalanblowso.identityaccess.api.EstablishmentPerimeterNotFoundException("hors perimetre"))
                .when(guard).assertCanReadLearner(accountId.toString(), learnerId);

        mvc.perform(get("/bff/home/timetable")
                        .param("learnerId", learnerId.toString())
                        .param("date", "2026-09-01")
                        .sessionAttr("bff.sub", accountId.toString()))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsAbsencesForLinkedLearner() throws Exception {
        AccountAccessGuard guard = mock(AccountAccessGuard.class);
        EnrollmentFacade enrollmentFacade = mock(EnrollmentFacade.class);
        TeachingFacade teachingFacade = mock(TeachingFacade.class);
        AttendanceFacade attendanceFacade = mock(AttendanceFacade.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BffHomeController(guard, enrollmentFacade, teachingFacade, attendanceFacade, mock(AcademicStructureFacade.class), mock(SchoolYearFacade.class), mock(EstablishmentPerimeterApi.class), mock(CurrentAccountIdResolver.class), mock(JdbcTemplate.class))).build();

        UUID accountId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        when(attendanceFacade.findAbsencesForLearner(learnerId)).thenReturn(java.util.List.of());

        mvc.perform(get("/bff/home/absences")
                        .param("learnerId", learnerId.toString())
                        .sessionAttr("bff.sub", accountId.toString()))
                .andExpect(status().isOk());

        verify(guard).assertCanReadLearner(accountId.toString(), learnerId);
    }

    @Test
    void returns401ForAbsencesWhenNoSubject() throws Exception {
        AccountAccessGuard guard = mock(AccountAccessGuard.class);
        EnrollmentFacade enrollmentFacade = mock(EnrollmentFacade.class);
        TeachingFacade teachingFacade = mock(TeachingFacade.class);
        AttendanceFacade attendanceFacade = mock(AttendanceFacade.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BffHomeController(guard, enrollmentFacade, teachingFacade, attendanceFacade, mock(AcademicStructureFacade.class), mock(SchoolYearFacade.class), mock(EstablishmentPerimeterApi.class), mock(CurrentAccountIdResolver.class), mock(JdbcTemplate.class))).build();

        mvc.perform(get("/bff/home/absences")
                        .param("learnerId", UUID.randomUUID().toString()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void returns403ForAbsencesWhenAccessDenied() throws Exception {
        AccountAccessGuard guard = mock(AccountAccessGuard.class);
        EnrollmentFacade enrollmentFacade = mock(EnrollmentFacade.class);
        TeachingFacade teachingFacade = mock(TeachingFacade.class);
        AttendanceFacade attendanceFacade = mock(AttendanceFacade.class);
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new BffHomeController(guard, enrollmentFacade, teachingFacade, attendanceFacade, mock(AcademicStructureFacade.class), mock(SchoolYearFacade.class), mock(EstablishmentPerimeterApi.class), mock(CurrentAccountIdResolver.class), mock(JdbcTemplate.class))).build();

        UUID accountId = UUID.randomUUID();
        UUID learnerId = UUID.randomUUID();
        doThrow(new SecurityException("Acces refuse")).when(guard).assertCanReadLearner(accountId.toString(), learnerId);

        mvc.perform(get("/bff/home/absences")
                        .param("learnerId", learnerId.toString())
                        .sessionAttr("bff.sub", accountId.toString()))
                .andExpect(status().isForbidden());
    }
}
