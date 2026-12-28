package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.application.command.MoveTimetableCmd;
import ml.kalanblowso.teaching.application.command.UpdateTimetableCmd;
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

    public ManageTimetableService(TimetableRepository timetableRepository) {
        this.timetableRepository = timetableRepository;
    }

    public Timetable getById(UUID id) {
        return timetableRepository.findTimetableById(id)
                .orElseThrow(() -> new IllegalArgumentException("Creneau introuvable : " + id));
    }

    @Transactional
    public void update(UpdateTimetableCmd cmd) {
        Timetable existing = getById(cmd.id());
        Timetable updated = new Timetable(
                existing.id(),
                cmd.classId(),
                cmd.dayDate(),
                cmd.startTime(),
                cmd.endTime(),
                cmd.subjectId(),
                cmd.subjectLabel(),
                cmd.teacherId(),
                cmd.roomId(),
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
                cmd.newRoomId() != null ? cmd.newRoomId() : existing.roomId(),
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
}
