package ml.kalanblowso.teaching.adapter.in.web;

import ml.kalanblowso.identityaccess.api.EstablishmentPerimeterApi;
import ml.kalanblowso.academicstructure.api.CurrentAccountIdResolver;
import ml.kalanblowso.teaching.api.TeachingFacade;
import ml.kalanblowso.teaching.api.TimetableSlotView;
import ml.kalanblowso.teaching.application.port.in.AssignTeacherUseCase;
import ml.kalanblowso.teaching.application.port.in.CreateTimetableUseCase;
import ml.kalanblowso.teaching.application.port.in.DuplicateTimetableUseCase;
import ml.kalanblowso.teaching.application.port.input.GetClassScheduleUseCase;
import ml.kalanblowso.teaching.application.port.output.ClassScheduleContext;
import ml.kalanblowso.teaching.application.port.output.ClassScheduleContextPort;
import ml.kalanblowso.teaching.application.port.output.SubjectScheduleInfoPort;
import ml.kalanblowso.teaching.application.port.output.TeacherEligibilityPort;
import ml.kalanblowso.teaching.application.service.ManageTimetableService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TeachingControllerTest {

    @AfterEach
    void clear() { SecurityContextHolder.clearContext(); }

    @Test
    void shouldListTimetableForClassRange() {
        AssignTeacherUseCase assignTeacherUseCase = mock(AssignTeacherUseCase.class);
        CreateTimetableUseCase createTimetableUseCase = mock(CreateTimetableUseCase.class);
        TeachingFacade teachingFacade = mock(TeachingFacade.class);
        ManageTimetableService manageTimetableService = mock(ManageTimetableService.class);
        GetClassScheduleUseCase getClassScheduleUseCase = mock(GetClassScheduleUseCase.class);
        DuplicateTimetableUseCase duplicateUseCase = mock(DuplicateTimetableUseCase.class);
        EstablishmentPerimeterApi perimeterApi = mock(EstablishmentPerimeterApi.class);
        ClassScheduleContextPort classPort = mock(ClassScheduleContextPort.class);
        SubjectScheduleInfoPort subjectPort = mock(SubjectScheduleInfoPort.class);
        TeacherEligibilityPort teacherEligibilityPort = mock(TeacherEligibilityPort.class);
        CurrentAccountIdResolver accountIdResolver = mock(CurrentAccountIdResolver.class);

        TeachingController controller = new TeachingController(assignTeacherUseCase, createTimetableUseCase, teachingFacade, manageTimetableService, getClassScheduleUseCase, duplicateUseCase, perimeterApi, classPort, subjectPort, teacherEligibilityPort, accountIdResolver);

        UUID classId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();
        when(accountIdResolver.currentAccountId()).thenReturn(accountId);
        UUID etabId = UUID.randomUUID();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(accountId.toString(), "n/a", List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
        when(classPort.findByClassId(classId)).thenReturn(Optional.of(new ClassScheduleContext(classId, etabId, UUID.randomUUID())));
        doNothing().when(perimeterApi).assertCanAccess(accountId, etabId.toString());

        LocalDate from = LocalDate.of(2026, 9, 1);
        LocalDate to = LocalDate.of(2026, 9, 7);
        when(getClassScheduleUseCase.getClassSchedule(classId, from, to)).thenReturn(List.of(
                new TimetableSlotView(UUID.randomUUID(), java.time.LocalTime.of(8,0), java.time.LocalTime.of(9,0), "Maths", UUID.randomUUID(), "S1", "PLANNED", null)
        ));

        ResponseEntity<List<TimetableSlotView>> response = controller.getClassSchedule(classId, from, to);

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).hasSize(1);
    }
}
