package ml.kalanblowso.attendance.domain.dto;

public record AttendanceRecordDto(
        String enrollmentId,
        String sessionId,
        String status
) {
}
