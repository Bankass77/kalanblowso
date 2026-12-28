package ml.kalanblowso.attendance.application.service;

import ml.kalanblowso.attendance.api.AttendanceFacade;
import ml.kalanblowso.attendance.api.AttendanceRecordView;
import ml.kalanblowso.attendance.api.AbsenceSummaryView;
import ml.kalanblowso.attendance.application.port.in.AbsenceUseCase;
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
    private final AbsenceUseCase absenceUseCase;

    public AttendanceFacadeImpl(AttendanceRecordRepository attendanceRecordRepository,
                                AttendanceSessionRepository attendanceSessionRepository,
                                AbsenceUseCase absenceUseCase) {
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.attendanceSessionRepository = attendanceSessionRepository;
        this.absenceUseCase = absenceUseCase;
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

    @Override
    public java.util.List<AbsenceSummaryView> findAbsencesForLearner(java.util.UUID learnerId) {
        return absenceUseCase.listerAbsencesPourApprenant(learnerId).stream()
                .map(a -> new AbsenceSummaryView(a.id(), a.enrollmentId(), a.learnerId(), a.status(), a.date()))
                .toList();
    }
}
