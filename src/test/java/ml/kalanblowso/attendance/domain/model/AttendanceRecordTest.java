package ml.kalanblowso.attendance.domain.model;

import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AttendanceRecordTest {

    @Test
    void shouldLinkToEnrollmentAndSessionNotScalarStudentId() {
        UUID enrollmentId = UUID.randomUUID();
        AttendanceSessionId sessionId = new AttendanceSessionId(UUID.randomUUID());

        AttendanceRecord attendanceRecord = new AttendanceRecord(
                enrollmentId,
                sessionId,
                "PRESENT"
        );

        assertThat(attendanceRecord.enrollmentId()).isEqualTo(enrollmentId);
        assertThat(attendanceRecord.sessionId()).isEqualTo(sessionId);
    }
}
