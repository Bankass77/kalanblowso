package ml.kalanblowso.teaching.application.port.output;

import ml.kalanblowso.teaching.domain.model.Timetable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TimetableRepository {
    boolean existsByRoomAndPeriod(String roomId, String period);
    void save(Timetable timetable);
    Optional<Timetable> findTimetableById(UUID id);
    void deleteById(UUID id);
    List<Timetable> findByClassIdAndDayDateOrderByStartTimeAsc(UUID classId, LocalDate dayDate);
    List<Timetable> findByTeacherIdAndDayDate(UUID teacherId, LocalDate dayDate);
    List<Timetable> findByRoomIdAndDayDate(String roomId, LocalDate dayDate);
    List<Timetable> findByRoomIdIgnoreCaseAndDayDate(String roomId, LocalDate dayDate);
    List<Timetable> findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(UUID classId, LocalDate from, LocalDate to);
    Optional<Timetable> findByReplacesSlotId(UUID replacedSlotId);
}
