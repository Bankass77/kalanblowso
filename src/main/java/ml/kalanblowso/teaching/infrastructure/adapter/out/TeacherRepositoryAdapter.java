package ml.kalanblowso.teaching.infrastructure.adapter.out;

import ml.kalanblowso.teaching.application.port.output.TeacherAssignmentRepository;
import ml.kalanblowso.teaching.application.port.output.TeacherRepository;
import ml.kalanblowso.teaching.application.port.output.TimetableRepository;
import ml.kalanblowso.teaching.domain.model.Teacher;
import ml.kalanblowso.teaching.domain.model.TeacherAssignment;
import ml.kalanblowso.teaching.domain.vo.TeacherId;
import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity.TeacherAssignmentJpaEntity;
import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity.TeacherJpaEntity;
import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.repository.TeacherAssignmentJpaRepository;
import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.repository.TeacherJpaRepository;
import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.repository.TimetableJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import ml.kalanblowso.teaching.domain.model.Timetable;
import ml.kalanblowso.teaching.infrastructure.adapter.out.persistence.jpa.entity.TimetableJpaEntity;

@Component
public class TeacherRepositoryAdapter implements TeacherRepository, TeacherAssignmentRepository, TimetableRepository {

    private final TeacherJpaRepository teacherJpaRepository;
    private final TeacherAssignmentJpaRepository teacherAssignmentJpaRepository;
    private final TimetableJpaRepository timetableJpaRepository;

    public TeacherRepositoryAdapter(TeacherJpaRepository teacherJpaRepository,
                                    TeacherAssignmentJpaRepository teacherAssignmentJpaRepository,
                                    TimetableJpaRepository timetableJpaRepository) {
        this.teacherJpaRepository = teacherJpaRepository;
        this.teacherAssignmentJpaRepository = teacherAssignmentJpaRepository;
        this.timetableJpaRepository = timetableJpaRepository;
    }

    @Override
    public Optional<Teacher> findById(TeacherId id) {
        return teacherJpaRepository.findById(id.getId()).map(TeacherJpaEntity::toDomaine);
    }

    @Override
    public List<Teacher> findAll() {
        return teacherJpaRepository.findAll().stream().map(TeacherJpaEntity::toDomaine).toList();
    }

    @Override
    public boolean existsById(TeacherId id) {
        return teacherJpaRepository.existsById(id.getId());
    }

    @Override
    public void save(Teacher teacher) {
        teacherJpaRepository.save(new TeacherJpaEntity(
                teacher.id().getId(),
                teacher.nom(),
                teacher.prenoms(),
                teacher.email()
        ));
    }

    @Override
    public Optional<TeacherAssignment> findById(UUID id) {
        return teacherAssignmentJpaRepository.findById(id).map(TeacherAssignmentJpaEntity::toDomaine);
    }

    @Override
    public List<TeacherAssignment> findByTeacherIdAndPeriod(TeacherId teacherId, String period) {
        return teacherAssignmentJpaRepository.findByTeacherIdAndPeriod(teacherId.getId(), period).stream()
                .map(TeacherAssignmentJpaEntity::toDomaine)
                .toList();
    }

    @Override
    public void save(TeacherAssignment assignment) {
        teacherAssignmentJpaRepository.save(new TeacherAssignmentJpaEntity(
                UUID.randomUUID(),
                assignment.teacherId().getId(),
                assignment.classId(),
                assignment.period(),
                assignment.subjectId()
        ));
    }

    @Override
    public boolean existsByRoomAndPeriod(String roomId, String period) {
        return timetableJpaRepository.existsByRoomIdAndPeriod(roomId, period);
    }

    @Override
    public void save(Timetable timetable) {
        timetableJpaRepository.save(TimetableJpaEntity.fromDomaine(timetable));
    }

    @Override
    public List<Timetable> findByClassIdAndDayDateOrderByStartTimeAsc(UUID classId, LocalDate dayDate) {
        return timetableJpaRepository.findByClassIdAndDayDateOrderByStartTimeAsc(classId, dayDate)
                .stream().map(TimetableJpaEntity::toDomaine).toList();
    }

    @Override
    public List<Timetable> findByTeacherIdAndDayDate(UUID teacherId, LocalDate dayDate) {
        if (teacherId == null) return List.of();
        return timetableJpaRepository.findByTeacherIdAndDayDate(teacherId, dayDate).stream().map(TimetableJpaEntity::toDomaine).toList();
    }

    @Override
    public List<Timetable> findByRoomIdAndDayDate(String roomId, LocalDate dayDate) {
        return timetableJpaRepository.findByRoomIdAndDayDate(roomId, dayDate).stream().map(TimetableJpaEntity::toDomaine).toList();
    }

    @Override
    public List<Timetable> findByRoomIdIgnoreCaseAndDayDate(String roomId, LocalDate dayDate) {
        if (roomId == null) return List.of();
        return timetableJpaRepository.findByRoomIdIgnoreCaseAndDayDate(roomId, dayDate).stream().map(TimetableJpaEntity::toDomaine).toList();
    }

    @Override
    public Optional<Timetable> findTimetableById(UUID id) {
        return timetableJpaRepository.findById(id).map(TimetableJpaEntity::toDomaine);
    }

    @Override
    public void deleteById(UUID id) {
        timetableJpaRepository.deleteById(id);
    }

    @Override
    public List<Timetable> findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(UUID classId, LocalDate from, LocalDate to) {
        return timetableJpaRepository.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, from, to)
                .stream().map(TimetableJpaEntity::toDomaine).toList();
    }

    @Override
    public Optional<Timetable> findByReplacesSlotId(UUID replacedSlotId) {
        return timetableJpaRepository.findByReplacesSlotId(replacedSlotId).map(TimetableJpaEntity::toDomaine);
    }
}
