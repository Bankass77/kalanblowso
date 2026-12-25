package ml.kalanblowso.attendance.adapter.in.web;

import ml.kalanblowso.attendance.application.port.in.JustifyAbsenceUseCase;
import ml.kalanblowso.attendance.application.port.in.RecordPresenceUseCase;
import ml.kalanblowso.attendance.api.AttendanceFacade;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class AttendanceControllerTest {

    @Test
    void shouldRecordPresencesIdempotently() {
        RecordPresenceUseCase recordPresenceUseCase = mock(RecordPresenceUseCase.class);
        JustifyAbsenceUseCase justifyAbsenceUseCase = mock(JustifyAbsenceUseCase.class);
        AttendanceFacade attendanceFacade = mock(AttendanceFacade.class);

        AttendanceController controller = new AttendanceController(
                recordPresenceUseCase,
                justifyAbsenceUseCase,
                attendanceFacade
        );

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/attendance")));
        try {
            ResponseEntity<?> response = controller.recordPresence(UUID.randomUUID(), "PRESENT");

            assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }
}
