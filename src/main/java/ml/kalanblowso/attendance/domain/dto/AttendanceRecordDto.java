package ml.kalanblowso.attendance.domain.dto;

import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;

public record AttendanceRecordDto(
        String enrollmentId,
        AttendanceSessionId sessionId,
        String status
) {
}
