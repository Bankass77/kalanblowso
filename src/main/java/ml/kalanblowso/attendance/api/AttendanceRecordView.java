package ml.kalanblowso.attendance.api;

import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;

public record AttendanceRecordView(
        String enrollmentId,
        AttendanceSessionId sessionId,
        String status
) {
}
