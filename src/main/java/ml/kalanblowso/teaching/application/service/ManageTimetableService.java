package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.application.command.MoveTimetableCmd;
import ml.kalanblowso.teaching.application.command.UpdateTimetableCmd;
import ml.kalanblowso.teaching.application.port.output.ClassScheduleContext;
import ml.kalanblowso.teaching.application.port.output.ClassScheduleContextPort;
import ml.kalanblowso.teaching.application.port.output.SchoolYearPeriod;
import ml.kalanblowso.teaching.application.port.output.SchoolYearPeriodPort;
import ml.kalanblowso.teaching.application.port.output.SubjectScheduleInfo;
import ml.kalanblowso.teaching.application.port.output.SubjectScheduleInfoPort;
import ml.kalanblowso.teaching.application.port.output.TeacherEligibilityPort;
import ml.kalanblowso.teaching.application.port.output.TimetableRepository;
import ml.kalanblowso.teaching.domain.model.Timetable;
import ml.kalanblowso.teaching.domain.model.TimetableStatus;
import ml.kalanblowso.teaching.domain.service.TimetableConflictDetector;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class ManageTimetableService {

    private final TimetableRepository timetableRepository;
    private final ClassScheduleContextPort classScheduleContextPort;
    private final SubjectScheduleInfoPort subjectScheduleInfoPort;
    private final SchoolYearPeriodPort schoolYearPeriodPort;
    private final TeacherEligibilityPort teacherEligibilityPort;

    public ManageTimetableService(TimetableRepository timetableRepository,
                                  ClassScheduleContextPort classScheduleContextPort,
                                  SubjectScheduleInfoPort subjectScheduleInfoPort,
                                  SchoolYearPeriodPort schoolYearPeriodPort,
                                  TeacherEligibilityPort teacherEligibilityPort) {
        this.timetableRepository = timetableRepository;
        this.classScheduleContextPort = classScheduleContextPort;
        this.subjectScheduleInfoPort = subjectScheduleInfoPort;
        this.schoolYearPeriodPort = schoolYearPeriodPort;
        this.teacherEligibilityPort = teacherEligibilityPort;
    }

    public Timetable getById(UUID id) {
        return timetableRepository.findTimetableById(id)
                .orElseThrow(() -> new IllegalArgumentException("Creneau introuvable : " + id));
    }

    @Transactional
    public void update(UpdateTimetableCmd cmd) {
        Timetable existing = getById(cmd.id());
        validateScheduleRules(cmd.classId(), cmd.dayDate(), cmd.subjectId(), cmd.teacherId());
        String roomId = cmd.roomId() == null ? null : cmd.roomId().trim();
        Timetable updated = new Timetable(
                existing.id(),
                cmd.classId(),
                cmd.dayDate(),
                cmd.startTime(),
                cmd.endTime(),
                cmd.subjectId(),
                cmd.subjectLabel(),
                cmd.teacherId(),
                roomId,
                cmd.period(),
                existing.status(),
                existing.movedNote(),
                existing.replacesSlotId()
        );
        validateNoConflicts(updated);
        timetableRepository.save(updated);
    }

    @Transactional
    public void delete(UUID id) {
        Timetable existing = getById(id);
        // §8.2: supprimer un creneau MOVED qui a un remplacant -> 409
        if (existing.isMoved() && timetableRepository.findByReplacesSlotId(id).isPresent()) {
            throw new IllegalStateException("Impossible de supprimer un creneau deplace qui a un remplaçant");
        }
        // §8.1: supprimer un creneau de remplacement remet l'ancien en PLANNED, 409 en cas de conflit
        if (existing.replacesSlotId() != null) {
            Timetable replaced = getById(existing.replacesSlotId());
            Timetable restored = new Timetable(
                    replaced.id(), replaced.classId(), replaced.dayDate(), replaced.startTime(), replaced.endTime(),
                    replaced.subjectId(), replaced.subjectLabel(), replaced.teacherId(), replaced.roomId(), replaced.period(),
                    TimetableStatus.PLANNED, null, replaced.replacesSlotId()
            );
            validateNoConflicts(restored);
            timetableRepository.deleteById(id);
            timetableRepository.save(restored);
            return;
        }
        timetableRepository.deleteById(id);
    }

    @Transactional
    public void cancel(UUID id) {
        Timetable existing = getById(id);
        if (existing.isCancelled()) return;
        timetableRepository.save(new Timetable(
                existing.id(), existing.classId(), existing.dayDate(), existing.startTime(), existing.endTime(),
                existing.subjectId(), existing.subjectLabel(), existing.teacherId(), existing.roomId(), existing.period(),
                TimetableStatus.CANCELLED, existing.movedNote(), existing.replacesSlotId()
        ));
    }

    @Transactional
    public void reactivate(UUID id) {
        Timetable existing = getById(id);
        if (existing.status() == TimetableStatus.PLANNED) return;
        Timetable restored = new Timetable(
                existing.id(), existing.classId(), existing.dayDate(), existing.startTime(), existing.endTime(),
                existing.subjectId(), existing.subjectLabel(), existing.teacherId(), existing.roomId(), existing.period(),
                TimetableStatus.PLANNED, null, existing.replacesSlotId()
        );
        validateNoConflicts(restored);
        timetableRepository.save(restored);
    }

    @Transactional
    public void move(MoveTimetableCmd cmd) {
        Timetable existing = getById(cmd.slotId());
        if (existing.isCancelled()) {
            throw new IllegalStateException("Impossible de déplacer un creneau annulé");
        }
        if (existing.isMoved() && timetableRepository.findByReplacesSlotId(existing.id()).isPresent()) {
            throw new IllegalStateException("Impossible de déplacer un creneau déjà déplacé");
        }
        validateScheduleRules(existing.classId(), cmd.newDayDate(), existing.subjectId(), existing.teacherId());
        String newRoomId = cmd.newRoomId() != null ? cmd.newRoomId().trim() : existing.roomId();
        // mark original as MOVED
        Timetable moved = new Timetable(
                existing.id(), existing.classId(), existing.dayDate(), existing.startTime(), existing.endTime(),
                existing.subjectId(), existing.subjectLabel(), existing.teacherId(), existing.roomId(), existing.period(),
                TimetableStatus.MOVED, cmd.movedNote(), existing.replacesSlotId()
        );
        // new replacement slot
        Timetable replacement = new Timetable(
                cmd.newSlotId() != null ? cmd.newSlotId() : UUID.randomUUID(),
                existing.classId(),
                cmd.newDayDate(),
                cmd.newStartTime(),
                cmd.newEndTime(),
                existing.subjectId(),
                existing.subjectLabel(),
                existing.teacherId(),
                newRoomId,
                cmd.newPeriod() != null ? cmd.newPeriod() : existing.period(),
                TimetableStatus.PLANNED,
                null,
                existing.id()
        );
        validateNoConflicts(replacement);
        timetableRepository.save(moved);
        timetableRepository.save(replacement);
    }

    private void validateNoConflicts(Timetable candidate) {
        List<String> conflicts = TimetableConflictDetector.conflicts(
                candidate,
                timetableRepository.findByClassIdAndDayDateOrderByStartTimeAsc(candidate.classId(), candidate.dayDate()),
                timetableRepository.findByTeacherIdAndDayDate(candidate.teacherId(), candidate.dayDate()),
                timetableRepository.findByRoomIdIgnoreCaseAndDayDate(candidate.roomId(), candidate.dayDate())
        );
        if (!conflicts.isEmpty()) {
            throw new IllegalStateException(String.join(" ", conflicts));
        }
    }

    private void validateScheduleRules(java.util.UUID classId, java.time.LocalDate dayDate, java.util.UUID subjectId, java.util.UUID teacherId) {
        ClassScheduleContext classContext = classScheduleContextPort.findByClassId(classId)
                .orElseThrow(() -> new IllegalArgumentException("Classe introuvable : " + classId));
        SubjectScheduleInfo subject = subjectScheduleInfoPort.findById(subjectId)
                .orElseThrow(() -> new IllegalArgumentException("Matière introuvable : " + subjectId));
        if (!subject.active()) throw new IllegalArgumentException("La matière n'est pas active");
        if (!classContext.establishmentId().equals(subject.establishmentId())) {
            throw new IllegalArgumentException("La matière n'appartient pas au même établissement que la classe");
        }
        SchoolYearPeriod schoolYear = schoolYearPeriodPort.findById(classContext.schoolYearId())
                .orElseThrow(() -> new IllegalArgumentException("Année scolaire introuvable : " + classContext.schoolYearId()));
        if (schoolYear.startDate() == null || schoolYear.endDate() == null) {
            throw new IllegalStateException("L'année scolaire n'a pas de dates de début et de fin");
        }
        if (dayDate.isBefore(schoolYear.startDate()) || dayDate.isAfter(schoolYear.endDate())) {
            throw new IllegalArgumentException("La date est hors de l'année scolaire de la classe");
        }
        if (teacherId != null && !teacherEligibilityPort.isActiveTeacherInEstablishment(teacherId, classContext.establishmentId())) {
            throw new IllegalArgumentException("Enseignant non autorisé pour cet établissement");
        }
    }
}
