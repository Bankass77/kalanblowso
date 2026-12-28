package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.application.command.DuplicateTimetableCmd;
import ml.kalanblowso.teaching.application.port.in.DuplicateTimetableUseCase;
import ml.kalanblowso.teaching.application.port.output.*;
import ml.kalanblowso.teaching.domain.model.Timetable;
import ml.kalanblowso.teaching.domain.model.TimetableStatus;
import ml.kalanblowso.teaching.domain.service.TimetableConflictDetector;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
public class DuplicateTimetableService implements DuplicateTimetableUseCase {

    private final TimetableRepository timetableRepository;
    private final ClassScheduleContextPort classScheduleContextPort;
    private final SubjectScheduleInfoPort subjectScheduleInfoPort;
    private final SchoolYearPeriodPort schoolYearPeriodPort;
    private final TeacherEligibilityPort teacherEligibilityPort;

    public DuplicateTimetableService(TimetableRepository timetableRepository,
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
    public DuplicateTimetableResult preview(DuplicateTimetableCmd cmd) {
        return compute(cmd, false);
    }

    @Override
    @Transactional
    public DuplicateTimetableResult execute(DuplicateTimetableCmd cmd) {
        return compute(cmd, true);
    }

    private DuplicateTimetableResult compute(DuplicateTimetableCmd cmd, boolean persist) {
        validate(cmd);
        ClassScheduleContext ctx = classScheduleContextPort.findByClassId(cmd.classId())
                .orElseThrow(() -> new IllegalArgumentException("Classe introuvable : " + cmd.classId()));
        SchoolYearPeriod year = schoolYearPeriodPort.findById(ctx.schoolYearId())
                .orElseThrow(() -> new IllegalArgumentException("Année scolaire introuvable : " + ctx.schoolYearId()));
        if (year.startDate() == null || year.endDate() == null) {
            throw new IllegalStateException("L'année scolaire n'a pas de dates de début et de fin");
        }
        validateWithinSchoolYear(cmd.sourceWeekStart(), cmd.sourceWeekStart().plusDays(6), year);
        validateWithinSchoolYear(cmd.targetStart(), cmd.targetEnd(), year);

        LocalDate sourceStart = cmd.sourceWeekStart();
        LocalDate sourceEnd = sourceStart.plusDays(6);
        if (!cmd.targetEnd().isBefore(sourceStart) && !cmd.targetStart().isAfter(sourceEnd)) {
            throw new IllegalArgumentException("La semaine source ne doit pas être une cible");
        }

        Set<LocalDate> excludedMondays = new HashSet<>();
        if (cmd.excludedWeekStarts() != null) {
            for (LocalDate d : cmd.excludedWeekStarts()) {
                requireMonday(d, "excludedWeekStarts");
                excludedMondays.add(d);
            }
        }

        List<Timetable> sourceSlots = timetableRepository
                .findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(cmd.classId(), sourceStart, sourceEnd);

        // preload target existing slots by day for duplicate detection / conflicts
        List<Timetable> targetExisting = timetableRepository
                .findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(cmd.classId(), cmd.targetStart(), cmd.targetEnd());
        Map<LocalDate, List<Timetable>> existingByDay = new HashMap<>();
        for (Timetable t : targetExisting) {
            existingByDay.computeIfAbsent(t.dayDate(), k -> new ArrayList<>()).add(t);
        }

        // also consider source exceptions report context (cancelled/moved/replacements in source) - we report as ignored
        List<DuplicateTimetableResult.Item> items = new ArrayList<>();
        List<Timetable> toSave = new ArrayList<>();

        // report source exceptions
        for (Timetable s : sourceSlots) {
            if (s.isCancelled() || s.isMoved() || s.replacesSlotId() != null) {
                items.add(new DuplicateTimetableResult.Item(s.id(), null, s.startTime(), s.endTime(), s.subjectLabel(),
                        DuplicateTimetableResult.Status.IGNORED, reasonForSourceException(s)));
            }
        }

        // copyable source slots only
        List<Timetable> copyable = sourceSlots.stream()
                .filter(s -> !s.isCancelled() && !s.isMoved() && s.replacesSlotId() == null)
                .toList();

        for (LocalDate targetWeekMonday = mondayOf(cmd.targetStart()); !targetWeekMonday.isAfter(cmd.targetEnd()); targetWeekMonday = targetWeekMonday.plusWeeks(1)) {
            if (targetWeekMonday.equals(sourceStart)) continue; // source week never target
            if (excludedMondays.contains(targetWeekMonday)) continue;
            for (Timetable s : copyable) {
                int offset = s.dayDate().getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue(); // 0..6
                LocalDate targetDate = targetWeekMonday.plusDays(offset);
                if (targetDate.isBefore(cmd.targetStart()) || targetDate.isAfter(cmd.targetEnd())) continue;
                if (targetDate.isBefore(sourceStart.plusDays(0)) && targetDate.isAfter(sourceEnd)) {
                    // no-op, kept for clarity
                }
                // skip if falls into source week
                if (!targetDate.isBefore(sourceStart) && !targetDate.isAfter(sourceEnd)) continue;
                // excluded week check by date's monday
                LocalDate targetMonday = mondayOf(targetDate);
                if (excludedMondays.contains(targetMonday)) continue;

                // subject/teacher validity
                String invalidReason = invalidReason(s, ctx);
                if (invalidReason != null) {
                    items.add(item(s, targetDate, DuplicateTimetableResult.Status.IGNORED, invalidReason));
                    continue;
                }

                // identical already present
                List<Timetable> dayExisting = existingByDay.getOrDefault(targetDate, List.of());
                if (isAlreadyPresent(s, targetDate, dayExisting)) {
                    items.add(item(s, targetDate, DuplicateTimetableResult.Status.ALREADY_EXISTS, "déjà présent"));
                    continue;
                }

                Timetable candidate = new Timetable(UUID.randomUUID(), cmd.classId(), targetDate, s.startTime(), s.endTime(),
                        s.subjectId(), s.subjectLabel(), s.teacherId(), s.roomId(), s.period(), TimetableStatus.PLANNED, null, null);

                List<Timetable> sameClass = new ArrayList<>(dayExisting);
                // include candidates planned in same compute to avoid intra-batch duplicates/conflicts
                for (Timetable planned : toSave) {
                    if (planned.dayDate().equals(targetDate)) sameClass.add(planned);
                }
                List<String> conflicts = TimetableConflictDetector.conflicts(
                        candidate,
                        sameClass,
                        timetableRepository.findByTeacherIdAndDayDate(s.teacherId(), targetDate),
                        timetableRepository.findByRoomIdIgnoreCaseAndDayDate(s.roomId(), targetDate)
                );
                if (!conflicts.isEmpty()) {
                    items.add(item(s, targetDate, DuplicateTimetableResult.Status.CONFLICT, String.join(" ", conflicts)));
                    continue;
                }

                items.add(item(s, targetDate, DuplicateTimetableResult.Status.TO_CREATE, null));
                toSave.add(candidate);
                existingByDay.computeIfAbsent(targetDate, k -> new ArrayList<>()).add(candidate);
            }
        }

        if (persist) {
            for (Timetable t : toSave) {
                timetableRepository.save(t);
            }
        }

        int toCreate = (int) items.stream().filter(i -> i.status() == DuplicateTimetableResult.Status.TO_CREATE).count();
        int conflicts = (int) items.stream().filter(i -> i.status() == DuplicateTimetableResult.Status.CONFLICT).count();
        int ignored = (int) items.stream().filter(i -> i.status() == DuplicateTimetableResult.Status.IGNORED || i.status() == DuplicateTimetableResult.Status.ALREADY_EXISTS).count();
        return new DuplicateTimetableResult(items, toCreate, conflicts, ignored);
    }

    private void validate(DuplicateTimetableCmd cmd) {
        if (cmd.classId() == null) throw new IllegalArgumentException("La classe est obligatoire");
        requireMonday(cmd.sourceWeekStart(), "sourceWeekStart");
        if (cmd.targetStart() == null || cmd.targetEnd() == null) throw new IllegalArgumentException("La période cible est obligatoire");
        if (cmd.targetEnd().isBefore(cmd.targetStart())) throw new IllegalArgumentException("La date de fin cible doit être après le début");
        if (cmd.excludedWeekStarts() != null) {
            for (LocalDate d : cmd.excludedWeekStarts()) requireMonday(d, "excludedWeekStarts");
        }
    }

    private void validateWithinSchoolYear(LocalDate start, LocalDate end, SchoolYearPeriod year) {
        if (start.isBefore(year.startDate()) || end.isAfter(year.endDate())) {
            throw new IllegalArgumentException("La période est hors de l'année scolaire de la classe");
        }
    }

    private void requireMonday(LocalDate date, String field) {
        if (date == null || date.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new IllegalArgumentException("Le champ " + field + " doit être un lundi (AAAA-MM-JJ)");
        }
    }

    private LocalDate mondayOf(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private String invalidReason(Timetable source, ClassScheduleContext ctx) {
        Optional<SubjectScheduleInfo> subjectOpt = subjectScheduleInfoPort.findById(source.subjectId());
        if (subjectOpt.isEmpty() || !subjectOpt.get().active()) {
            return "Matière inactive ou introuvable";
        }
        if (!ctx.establishmentId().equals(subjectOpt.get().establishmentId())) {
            return "Matière hors périmètre";
        }
        if (source.teacherId() != null && !teacherEligibilityPort.isActiveTeacherInEstablishment(source.teacherId(), ctx.establishmentId())) {
            return "enseignant qui n'est plus rattaché";
        }
        return null;
    }

    private boolean isAlreadyPresent(Timetable source, LocalDate targetDate, List<Timetable> dayExisting) {
        for (Timetable e : dayExisting) {
            if (e.dayDate().equals(targetDate)
                    && e.startTime().equals(source.startTime())
                    && e.endTime().equals(source.endTime())
                    && Objects.equals(e.subjectId(), source.subjectId())
                    && Objects.equals(e.teacherId(), source.teacherId())
                    && sameRoom(e.roomId(), source.roomId())
                    && Objects.equals(e.period(), source.period())) {
                return true;
            }
        }
        return false;
    }

    private boolean sameRoom(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.trim().equalsIgnoreCase(b.trim());
    }

    private String reasonForSourceException(Timetable s) {
        if (s.isCancelled()) return "créneau source annulé";
        if (s.isMoved()) return "créneau source déplacé";
        if (s.replacesSlotId() != null) return "créneau de remplacement";
        return "ignoré";
    }

    private DuplicateTimetableResult.Item item(Timetable s, LocalDate targetDate, DuplicateTimetableResult.Status status, String reason) {
        return new DuplicateTimetableResult.Item(s.id(), targetDate, s.startTime(), s.endTime(), s.subjectLabel(), status, reason);
    }
}
