package ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity.TimetableJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TimetableJpaRepository extends JpaRepository<TimetableJpaEntity, UUID> {
    boolean existsByRoomIdAndPeriod(String roomId, String period);
    boolean existsBySubjectId(UUID subjectId);
    List<TimetableJpaEntity> findByClassIdAndDayDateOrderByStartTimeAsc(UUID classId, LocalDate dayDate);
    List<TimetableJpaEntity> findByTeacherIdAndDayDate(UUID teacherId, LocalDate dayDate);
    List<TimetableJpaEntity> findByRoomIdAndDayDate(String roomId, LocalDate dayDate);
    List<TimetableJpaEntity> findByRoomIdIgnoreCaseAndDayDate(String roomId, LocalDate dayDate);
    List<TimetableJpaEntity> findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(UUID classId, LocalDate from, LocalDate to);
    Optional<TimetableJpaEntity> findByReplacesSlotId(UUID replacesSlotId);
}
