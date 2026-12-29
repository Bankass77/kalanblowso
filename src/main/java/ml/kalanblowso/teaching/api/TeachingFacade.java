package ml.kalanblowso.teaching.api;

import ml.kalanblowso.teaching.domain.vo.TeacherId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TeachingFacade {
    Optional<TeacherView> findTeacher(TeacherId id);
    List<TeacherView> findAllTeachers();
    List<TimetableSlotView> getDaySchedule(UUID classId, LocalDate date);
}
