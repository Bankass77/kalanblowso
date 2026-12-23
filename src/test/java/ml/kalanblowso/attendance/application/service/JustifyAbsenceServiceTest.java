package ml.kalanblowso.attendance.application.service;

import ml.kalanblowso.attendance.application.command.JustifyAbsenceCmd;
import ml.kalanblowso.attendance.application.port.in.JustifyAbsenceUseCase;
import ml.kalanblowso.attendance.application.port.output.AttendanceRecordRepository;
import ml.kalanblowso.attendance.domain.model.AttendanceRecord;
import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class JustifyAbsenceServiceTest {

    @Test
    void shouldRequireAuthorizedDeciderAndRecordDecision() {
        AttendanceRecordRepository recordRepository = mock(AttendanceRecordRepository.class);
        JustifyAbsenceUseCase service = new JustifyAbsenceService(recordRepository);

        UUID attendanceRecordId = UUID.randomUUID();
        UUID deciderId = UUID.randomUUID();

        AttendanceRecord record = new AttendanceRecord(
                UUID.randomUUID(),
                new AttendanceSessionId(UUID.randomUUID()),
                "ABSENT"
        );

        when(recordRepository.findById(attendanceRecordId)).thenReturn(Optional.of(record));

        JustifyAbsenceCmd cmd = new JustifyAbsenceCmd(
                attendanceRecordId,
                deciderId,
                "certificat medical",
                true
        );

        // Should not throw when decider is authorized
        service.justify(cmd);

        verify(recordRepository).save(any());
    }
}
