package ml.kalanblowso.teaching.application.service;

import org.springframework.stereotype.Service;

import ml.kalanblowso.teaching.application.command.CreateTimetableCmd;
import ml.kalanblowso.teaching.application.port.in.CreateTimetableUseCase;
import ml.kalanblowso.teaching.application.port.output.TeacherRepository;
import ml.kalanblowso.teaching.application.port.output.TimetableRepository;
import ml.kalanblowso.teaching.domain.model.Timetable;
import ml.kalanblowso.teaching.domain.service.TimetableConflictDetector;
import ml.kalanblowso.teaching.domain.vo.TeacherId;

import java.util.List;
import java.util.UUID;

@Service
public class CreateTimetableService implements CreateTimetableUseCase {

    private final TimetableRepository timetableRepository;
    private final TeacherRepository teacherRepository;

    public CreateTimetableService(TimetableRepository timetableRepository, TeacherRepository teacherRepository) {
        this.timetableRepository = timetableRepository;
        this.teacherRepository = teacherRepository;
    }

    @Override
    public UUID create(CreateTimetableCmd cmd) {
        if (cmd.teacherId() != null && !teacherRepository.existsById(new TeacherId(cmd.teacherId()))) {
            throw new IllegalArgumentException("Enseignant introuvable : " + cmd.teacherId());
        }
        Timetable timetable = new Timetable(
                cmd.id(),
                cmd.classId(),
                cmd.dayDate(),
                cmd.startTime(),
                cmd.endTime(),
                cmd.subjectId(),
                cmd.subjectLabel(),
                cmd.teacherId(),
                cmd.roomId(),
                cmd.period(),
                cmd.status(),
                cmd.movedNote(),
                cmd.replacesSlotId()
        );
        List<String> conflicts = TimetableConflictDetector.conflicts(
                timetable,
                timetableRepository.findByClassIdAndDayDateOrderByStartTimeAsc(cmd.classId(), cmd.dayDate()),
                timetableRepository.findByTeacherIdAndDayDate(cmd.teacherId(), cmd.dayDate()),
                timetableRepository.findByRoomIdAndDayDate(cmd.roomId(), cmd.dayDate())
        );
        if (!conflicts.isEmpty()) {
            throw new IllegalStateException(String.join(" ", conflicts));
        }
        timetableRepository.save(timetable);
        return cmd.id();
    }
}
