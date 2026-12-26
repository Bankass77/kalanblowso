package ml.kalanblowso.teaching.application.port.output;

import ml.kalanblowso.teaching.domain.model.Timetable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TimetableRepository {
    boolean existsByRoomAndPeriod(String roomId, String period);
    void save(Timetable timetable);
    List<Timetable> findByClassIdAndDayDateOrderByStartTimeAsc(UUID classId, LocalDate dayDate);
    List<Timetable> findByTeacherIdAndDayDate(UUID teacherId, LocalDate dayDate);
    List<Timetable> findByRoomIdAndDayDate(String roomId, LocalDate dayDate);
}
