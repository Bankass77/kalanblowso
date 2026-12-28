package ml.kalanblowso.attendance.application.service;

import ml.kalanblowso.attendance.api.AttendanceRecordView;
import ml.kalanblowso.attendance.application.port.output.AttendanceRecordRepository;
import ml.kalanblowso.attendance.application.port.output.AttendanceSessionRepository;
import ml.kalanblowso.attendance.domain.model.AttendanceRecord;
import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AttendanceFacadeImplTest {

    @Test
    void shouldFindAttendanceBySession() {
        AttendanceRecordRepository recordRepository = mock(AttendanceRecordRepository.class);
        AttendanceSessionRepository sessionRepository = mock(AttendanceSessionRepository.class);
        AttendanceFacadeImpl facade = new AttendanceFacadeImpl(recordRepository, sessionRepository, mock(ml.kalanblowso.attendance.application.port.in.AbsenceUseCase.class));
        AttendanceSessionId sessionId = new AttendanceSessionId(UUID.randomUUID());
        UUID enrollmentId = UUID.randomUUID();
        when(sessionRepository.existsById(sessionId)).thenReturn(true);
        when(recordRepository.findBySessionId(sessionId)).thenReturn(List.of(
                new AttendanceRecord(enrollmentId, sessionId, "PRESENT")));

        Optional<List<AttendanceRecordView>> views = facade.findAttendance(sessionId);

        assertThat(views).isPresent();
        assertThat(views.get()).hasSize(1);
        assertThat(views.get().get(0).enrollmentId()).isEqualTo(enrollmentId.toString());
        assertThat(views.get().get(0).sessionId()).isEqualTo(sessionId);
        assertThat(views.get().get(0).status()).isEqualTo("PRESENT");
    }

    @Test
    void shouldReturnEmptyForUnknownSession() {
        AttendanceRecordRepository recordRepository = mock(AttendanceRecordRepository.class);
        AttendanceSessionRepository sessionRepository = mock(AttendanceSessionRepository.class);
        AttendanceFacadeImpl facade = new AttendanceFacadeImpl(recordRepository, sessionRepository, mock(ml.kalanblowso.attendance.application.port.in.AbsenceUseCase.class));
        AttendanceSessionId sessionId = new AttendanceSessionId(UUID.randomUUID());
        when(sessionRepository.existsById(sessionId)).thenReturn(false);

        assertThat(facade.findAttendance(sessionId)).isEmpty();
    }
}
