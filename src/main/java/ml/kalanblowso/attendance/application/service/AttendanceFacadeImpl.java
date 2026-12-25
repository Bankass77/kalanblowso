package ml.kalanblowso.attendance.application.service;

import ml.kalanblowso.attendance.api.AttendanceFacade;
import ml.kalanblowso.attendance.api.AttendanceRecordView;
import ml.kalanblowso.attendance.application.port.output.AttendanceRecordRepository;
import ml.kalanblowso.attendance.application.port.output.AttendanceSessionRepository;
import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AttendanceFacadeImpl implements AttendanceFacade {

    private final AttendanceRecordRepository attendanceRecordRepository;
    private final AttendanceSessionRepository attendanceSessionRepository;

    public AttendanceFacadeImpl(AttendanceRecordRepository attendanceRecordRepository,
                                AttendanceSessionRepository attendanceSessionRepository) {
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.attendanceSessionRepository = attendanceSessionRepository;
    }

    @Override
    public Optional<List<AttendanceRecordView>> findAttendance(AttendanceSessionId sessionId) {
        if (!attendanceSessionRepository.existsById(sessionId)) {
            return Optional.empty();
        }
        List<AttendanceRecordView> views = attendanceRecordRepository.findBySessionId(sessionId).stream()
                .map(attendanceRecord -> new AttendanceRecordView(
                        attendanceRecord.enrollmentId().toString(),
                        attendanceRecord.sessionId(),
                        attendanceRecord.status()))
                .toList();
        return Optional.of(views);
    }
}
