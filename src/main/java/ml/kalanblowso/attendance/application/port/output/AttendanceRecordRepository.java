package ml.kalanblowso.attendance.application.port.output;

import ml.kalanblowso.attendance.domain.model.AttendanceRecord;
import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceRecordRepository {
    Optional<AttendanceRecord> findById(UUID id);
    void save(AttendanceRecord attendanceRecord);
    List<AttendanceRecord> findBySessionId(AttendanceSessionId sessionId);
}
