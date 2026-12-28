package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.application.command.DuplicateTimetableCmd;
import ml.kalanblowso.teaching.application.port.output.*;
import ml.kalanblowso.teaching.domain.model.Timetable;
import ml.kalanblowso.teaching.domain.model.TimetableStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class DuplicateTimetableServiceTest {

    TimetableRepository repo;
    ClassScheduleContextPort classPort;
    SubjectScheduleInfoPort subjectPort;
    SchoolYearPeriodPort yearPort;
    TeacherEligibilityPort teacherPort;
    DuplicateTimetableService service;

    UUID classId = UUID.randomUUID();
    UUID etabId = UUID.randomUUID();
    UUID schoolYearId = UUID.randomUUID();
    UUID subjectId = UUID.randomUUID();
    UUID teacherId = UUID.randomUUID();

    LocalDate monday = LocalDate.of(2026, 9, 7); // Monday
    LocalDate nextMonday = LocalDate.of(2026, 9, 14);

    @BeforeEach
    void setUp() {
        repo = mock(TimetableRepository.class);
        classPort = mock(ClassScheduleContextPort.class);
        subjectPort = mock(SubjectScheduleInfoPort.class);
        yearPort = mock(SchoolYearPeriodPort.class);
        teacherPort = mock(TeacherEligibilityPort.class);
        service = new DuplicateTimetableService(repo, classPort, subjectPort, yearPort, teacherPort);

        when(classPort.findByClassId(classId)).thenReturn(Optional.of(new ClassScheduleContext(classId, etabId, schoolYearId)));
        when(yearPort.findById(schoolYearId)).thenReturn(Optional.of(new SchoolYearPeriod(schoolYearId, LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30))));
        when(subjectPort.findById(subjectId)).thenReturn(Optional.of(new SubjectScheduleInfo(subjectId, etabId, true)));
        when(teacherPort.isActiveTeacherInEstablishment(teacherId, etabId)).thenReturn(true);
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(any(), any(), any())).thenReturn(List.of());
        when(repo.findByTeacherIdAndDayDate(any(), any())).thenReturn(List.of());
        when(repo.findByRoomIdIgnoreCaseAndDayDate(any(), any())).thenReturn(List.of());
    }

    private Timetable slot(UUID id, LocalDate day, TimetableStatus status, UUID replaces) {
        return new Timetable(id, classId, day, LocalTime.of(8,0), LocalTime.of(9,0), subjectId, "Maths", teacherId, "S1", "P1", status, null, replaces);
    }

    @Test
    void preview_noWrite_andCreatesPlanned() {
        Timetable source = slot(UUID.randomUUID(), monday, TimetableStatus.PLANNED, null);
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, monday, monday.plusDays(6))).thenReturn(List.of(source));
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, nextMonday, nextMonday.plusDays(6))).thenReturn(List.of());

        var res = service.preview(new DuplicateTimetableCmd(classId, monday, nextMonday, nextMonday.plusDays(6), List.of()));

        assertThat(res.toCreate()).isEqualTo(1);
        assertThat(res.items()).hasSize(1);
        assertThat(res.items().get(0).status()).isEqualTo(DuplicateTimetableResult.Status.TO_CREATE);
        verify(repo, never()).save(any());
    }

    @Test
    void preview_ignoresCancelledMovedAndReplacement() {
        Timetable cancelled = slot(UUID.randomUUID(), monday, TimetableStatus.CANCELLED, null);
        Timetable moved = slot(UUID.randomUUID(), monday.plusDays(1), TimetableStatus.MOVED, null);
        Timetable replacement = slot(UUID.randomUUID(), monday.plusDays(2), TimetableStatus.PLANNED, UUID.randomUUID());
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, monday, monday.plusDays(6))).thenReturn(List.of(cancelled, moved, replacement));
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, nextMonday, nextMonday.plusDays(6))).thenReturn(List.of());

        var res = service.preview(new DuplicateTimetableCmd(classId, monday, nextMonday, nextMonday.plusDays(6), List.of()));

        assertThat(res.toCreate()).isZero();
        assertThat(res.items()).extracting(DuplicateTimetableResult.Item::status).containsOnly(DuplicateTimetableResult.Status.IGNORED);
    }

    @Test
    void preview_marksAlreadyPresent() {
        UUID srcId = UUID.randomUUID();
        Timetable source = slot(srcId, monday, TimetableStatus.PLANNED, null);
        Timetable existing = slot(UUID.randomUUID(), nextMonday, TimetableStatus.PLANNED, null);
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, monday, monday.plusDays(6))).thenReturn(List.of(source));
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, nextMonday, nextMonday.plusDays(6))).thenReturn(List.of(existing));

        var res = service.preview(new DuplicateTimetableCmd(classId, monday, nextMonday, nextMonday.plusDays(6), List.of()));

        assertThat(res.toCreate()).isZero();
        assertThat(res.ignored()).isEqualTo(1);
        assertThat(res.items().get(0).status()).isEqualTo(DuplicateTimetableResult.Status.ALREADY_EXISTS);
        assertThat(res.items().get(0).reason()).contains("déjà présent");
    }

    @Test
    void preview_marksConflict() {
        Timetable source = slot(UUID.randomUUID(), monday, TimetableStatus.PLANNED, null);
        Timetable conflicting = new Timetable(UUID.randomUUID(), UUID.randomUUID(), nextMonday, LocalTime.of(8,30), LocalTime.of(9,30), UUID.randomUUID(), "Hist", UUID.randomUUID(), "S1", "P1", TimetableStatus.PLANNED, null, null);
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, monday, monday.plusDays(6))).thenReturn(List.of(source));
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, nextMonday, nextMonday.plusDays(6))).thenReturn(List.of());
        when(repo.findByRoomIdIgnoreCaseAndDayDate("S1", nextMonday)).thenReturn(List.of(conflicting));

        var res = service.preview(new DuplicateTimetableCmd(classId, monday, nextMonday, nextMonday.plusDays(6), List.of()));

        assertThat(res.conflicts()).isEqualTo(1);
        assertThat(res.items().get(0).status()).isEqualTo(DuplicateTimetableResult.Status.CONFLICT);
    }

    @Test
    void preview_ignoresInactiveSubjectAndDetachedTeacher() {
        Timetable source = slot(UUID.randomUUID(), monday, TimetableStatus.PLANNED, null);
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, monday, monday.plusDays(6))).thenReturn(List.of(source));
        when(subjectPort.findById(subjectId)).thenReturn(Optional.of(new SubjectScheduleInfo(subjectId, etabId, false)));

        var res = service.preview(new DuplicateTimetableCmd(classId, monday, nextMonday, nextMonday.plusDays(6), List.of()));

        assertThat(res.ignored()).isEqualTo(1);
        assertThat(res.items().get(0).reason()).contains("Matière inactive");

        when(subjectPort.findById(subjectId)).thenReturn(Optional.of(new SubjectScheduleInfo(subjectId, etabId, true)));
        when(teacherPort.isActiveTeacherInEstablishment(teacherId, etabId)).thenReturn(false);
        var res2 = service.preview(new DuplicateTimetableCmd(classId, monday, nextMonday, nextMonday.plusDays(6), List.of()));
        assertThat(res2.items().get(0).reason()).contains("enseignant");
    }

    @Test
    void rejectsNonMondayAndOutOfSchoolYearAndSourceAsTarget() {
        assertThatThrownBy(() -> service.preview(new DuplicateTimetableCmd(classId, LocalDate.of(2026,9,8), nextMonday, nextMonday.plusDays(6), List.of())))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("lundi");
        assertThatThrownBy(() -> service.preview(new DuplicateTimetableCmd(classId, monday, LocalDate.of(2025,1,1), LocalDate.of(2025,1,7), List.of())))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("année scolaire");
        // source week never a target
        Timetable source = slot(UUID.randomUUID(), monday, TimetableStatus.PLANNED, null);
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, monday, monday.plusDays(6))).thenReturn(List.of(source));
        assertThatThrownBy(() -> service.preview(new DuplicateTimetableCmd(classId, monday, monday, monday.plusDays(6), List.of())))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("source");
    }

    @Test
    void execute_recalculatesAndCreatesOnlyNonConflicting() {
        Timetable source = slot(UUID.randomUUID(), monday, TimetableStatus.PLANNED, null);
        // preview would see no conflict
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, monday, monday.plusDays(6))).thenReturn(List.of(source));
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, nextMonday, nextMonday.plusDays(6))).thenReturn(List.of());
        // but at execute time a conflict appears
        Timetable conflicting = new Timetable(UUID.randomUUID(), UUID.randomUUID(), nextMonday, LocalTime.of(8,30), LocalTime.of(9,30), UUID.randomUUID(), "Hist", UUID.randomUUID(), "S1", "P1", TimetableStatus.PLANNED, null, null);
        when(repo.findByRoomIdIgnoreCaseAndDayDate("S1", nextMonday)).thenReturn(List.of(conflicting));

        var res = service.execute(new DuplicateTimetableCmd(classId, monday, nextMonday, nextMonday.plusDays(6), List.of()));

        assertThat(res.conflicts()).isEqualTo(1);
        assertThat(res.toCreate()).isZero();
        verify(repo, never()).save(any());
    }

    @Test
    void execute_createsSlots() {
        Timetable source = slot(UUID.randomUUID(), monday, TimetableStatus.PLANNED, null);
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, monday, monday.plusDays(6))).thenReturn(List.of(source));
        when(repo.findByClassIdAndDayDateBetweenOrderByDayDateAscStartTimeAsc(classId, nextMonday, nextMonday.plusDays(6))).thenReturn(List.of());

        var res = service.execute(new DuplicateTimetableCmd(classId, monday, nextMonday, nextMonday.plusDays(6), List.of()));

        assertThat(res.toCreate()).isEqualTo(1);
        ArgumentCaptor<Timetable> captor = ArgumentCaptor.forClass(Timetable.class);
        verify(repo).save(captor.capture());
        assertThat(captor.getValue().dayDate()).isEqualTo(nextMonday);
        assertThat(captor.getValue().status()).isEqualTo(TimetableStatus.PLANNED);
        assertThat(captor.getValue().replacesSlotId()).isNull();
    }
}
