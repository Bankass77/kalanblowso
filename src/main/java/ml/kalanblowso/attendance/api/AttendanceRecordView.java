package ml.kalanblowso.attendance.api;

public record AttendanceRecordView(
        String enrollmentId,
        String sessionId,
        String status
) {
}
