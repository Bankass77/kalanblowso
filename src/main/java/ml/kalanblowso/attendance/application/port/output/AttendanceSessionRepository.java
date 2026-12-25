package ml.kalanblowso.attendance.application.port.output;

import ml.kalanblowso.attendance.domain.model.AttendanceSession;
import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;

import java.util.Optional;

public interface AttendanceSessionRepository {
    Optional<AttendanceSession> findById(AttendanceSessionId id);
    boolean existsById(AttendanceSessionId id);
    void save(AttendanceSession session);
}
