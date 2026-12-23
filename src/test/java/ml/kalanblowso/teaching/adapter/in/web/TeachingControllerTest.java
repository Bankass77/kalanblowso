package ml.kalanblowso.teaching.adapter.in.web;

import ml.kalanblowso.teaching.api.TeachingFacade;
import ml.kalanblowso.teaching.application.port.in.AssignTeacherUseCase;
import ml.kalanblowso.teaching.application.port.in.CreateTimetableUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class TeachingControllerTest {

    @Test
    void shouldListTimetableForClass() {
        AssignTeacherUseCase assignTeacherUseCase = mock(AssignTeacherUseCase.class);
        CreateTimetableUseCase createTimetableUseCase = mock(CreateTimetableUseCase.class);
        TeachingFacade teachingFacade = mock(TeachingFacade.class);

        TeachingController controller = new TeachingController(assignTeacherUseCase, createTimetableUseCase, teachingFacade);

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("GET", "/api/timetables?class=CLASSE-A")));
        try {
            ResponseEntity<?> response = controller.timetablesForClass("CLASSE-A");

            assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }
}
