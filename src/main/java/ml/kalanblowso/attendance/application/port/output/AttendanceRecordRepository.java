package ml.kalanblowso.attendance.application.port.output;

import ml.kalanblowso.attendance.domain.model.AttendanceRecord;

import java.util.Optional;
import java.util.UUID;

public interface AttendanceRecordRepository {
    Optional<AttendanceRecord> findById(UUID id);
    void save(AttendanceRecord record);
}
