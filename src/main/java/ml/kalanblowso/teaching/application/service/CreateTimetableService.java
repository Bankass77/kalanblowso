package ml.kalanblowso.teaching.application.service;

import org.springframework.stereotype.Service;

import ml.kalanblowso.teaching.application.command.CreateTimetableCmd;
import ml.kalanblowso.teaching.application.port.in.CreateTimetableUseCase;
import ml.kalanblowso.teaching.application.port.output.ClassScheduleContext;
import ml.kalanblowso.teaching.application.port.output.ClassScheduleContextPort;
import ml.kalanblowso.teaching.application.port.output.SchoolYearPeriod;
import ml.kalanblowso.teaching.application.port.output.SchoolYearPeriodPort;
import ml.kalanblowso.teaching.application.port.output.SubjectScheduleInfo;
import ml.kalanblowso.teaching.application.port.output.SubjectScheduleInfoPort;
import ml.kalanblowso.teaching.application.port.output.TeacherEligibilityPort;
import ml.kalanblowso.teaching.application.port.output.TimetableRepository;
import ml.kalanblowso.teaching.domain.model.Timetable;
import ml.kalanblowso.teaching.domain.service.TimetableConflictDetector;

import java.util.List;
import java.util.UUID;

@Service
public class CreateTimetableService implements CreateTimetableUseCase {

    private final TimetableRepository timetableRepository;
    private final ClassScheduleContextPort classScheduleContextPort;
    private final SubjectScheduleInfoPort subjectScheduleInfoPort;
    private final SchoolYearPeriodPort schoolYearPeriodPort;
    private final TeacherEligibilityPort teacherEligibilityPort;

    public CreateTimetableService(TimetableRepository timetableRepository,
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

    @Override
    public UUID create(CreateTimetableCmd cmd) {
        if (cmd.classId() == null) throw new IllegalArgumentException("La classe est obligatoire");
        if (cmd.dayDate() == null) throw new IllegalArgumentException("La date est obligatoire");
        if (cmd.startTime() == null || cmd.endTime() == null) {
            throw new IllegalArgumentException("Les heures de début et de fin sont obligatoires");
        }
        if (cmd.subjectId() == null) throw new IllegalArgumentException("La matière est obligatoire");

        ClassScheduleContext classContext = classScheduleContextPort.findByClassId(cmd.classId())
                .orElseThrow(() -> new IllegalArgumentException("Classe introuvable : " + cmd.classId()));

        SubjectScheduleInfo subject = subjectScheduleInfoPort.findById(cmd.subjectId())
                .orElseThrow(() -> new IllegalArgumentException("Matière introuvable : " + cmd.subjectId()));
        if (!subject.active()) {
            throw new IllegalArgumentException("La matière n'est pas active");
        }
        if (!classContext.establishmentId().equals(subject.establishmentId())) {
            throw new IllegalArgumentException("La matière n'appartient pas au même établissement que la classe");
        }

        SchoolYearPeriod schoolYear = schoolYearPeriodPort.findById(classContext.schoolYearId())
                .orElseThrow(() -> new IllegalArgumentException("Année scolaire introuvable : " + classContext.schoolYearId()));
        if (schoolYear.startDate() == null || schoolYear.endDate() == null) {
            throw new IllegalStateException("L'année scolaire n'a pas de dates de début et de fin");
        }
        if (cmd.dayDate().isBefore(schoolYear.startDate()) || cmd.dayDate().isAfter(schoolYear.endDate())) {
            throw new IllegalArgumentException("La date est hors de l'année scolaire de la classe");
        }

        if (cmd.teacherId() != null
                && !teacherEligibilityPort.isActiveTeacherInEstablishment(cmd.teacherId(), classContext.establishmentId())) {
            throw new IllegalArgumentException("Enseignant non autorisé pour cet établissement");
        }

        String roomId = normalizeRoom(cmd.roomId());

        Timetable timetable = new Timetable(
                cmd.id(),
                cmd.classId(),
                cmd.dayDate(),
                cmd.startTime(),
                cmd.endTime(),
                cmd.subjectId(),
                cmd.subjectLabel(),
                cmd.teacherId(),
                roomId,
                cmd.period(),
                cmd.status(),
                cmd.movedNote(),
                cmd.replacesSlotId()
        );

        List<String> conflicts = TimetableConflictDetector.conflicts(
                timetable,
                timetableRepository.findByClassIdAndDayDateOrderByStartTimeAsc(cmd.classId(), cmd.dayDate()),
                timetableRepository.findByTeacherIdAndDayDate(cmd.teacherId(), cmd.dayDate()),
                timetableRepository.findByRoomIdIgnoreCaseAndDayDate(roomId, cmd.dayDate())
        );
        if (!conflicts.isEmpty()) {
            throw new IllegalStateException(String.join(" ", conflicts));
        }

        timetableRepository.save(timetable);
        return timetable.id();
    }

    private static String normalizeRoom(String roomId) {
        if (roomId == null) return null;
        return roomId.trim();
    }
}
