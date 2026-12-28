package ml.kalanblowso.attendance.api;

import ml.kalanblowso.attendance.domain.vo.AttendanceSessionId;

import java.util.List;
import java.util.Optional;

public interface AttendanceFacade {
    Optional<List<AttendanceRecordView>> findAttendance(AttendanceSessionId sessionId);
    java.util.List<AbsenceSummaryView> findAbsencesForLearner(java.util.UUID learnerId);
}
