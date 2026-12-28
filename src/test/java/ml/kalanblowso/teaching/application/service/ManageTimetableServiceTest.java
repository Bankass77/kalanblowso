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

class ManageTimetableServiceTest {

    private TimetableRepository repo;
    private ClassScheduleContextPort classPort;
    private SubjectScheduleInfoPort subjectPort;
    private SchoolYearPeriodPort schoolYearPort;
    private TeacherEligibilityPort teacherEligibilityPort;
    private ManageTimetableService service;

    private final UUID classId = UUID.randomUUID();
    private final UUID subjectId = UUID.randomUUID();
    private final UUID teacherId = UUID.randomUUID();
    private final LocalDate day = LocalDate.of(2026, 10, 1);

    @BeforeEach
    void setUp() {
        repo = mock(TimetableRepository.class);
        classPort = mock(ClassScheduleContextPort.class);
        subjectPort = mock(SubjectScheduleInfoPort.class);
        schoolYearPort = mock(SchoolYearPeriodPort.class);
        teacherEligibilityPort = mock(TeacherEligibilityPort.class);
        service = new ManageTimetableService(repo, classPort, subjectPort, schoolYearPort, teacherEligibilityPort);
        when(repo.findByClassIdAndDayDateOrderByStartTimeAsc(any(), any())).thenReturn(List.of());
        when(repo.findByTeacherIdAndDayDate(any(), any())).thenReturn(List.of());
        when(repo.findByRoomIdAndDayDate(any(), any())).thenReturn(List.of());
        when(repo.findByRoomIdIgnoreCaseAndDayDate(any(), any())).thenReturn(List.of());
        UUID etabId = UUID.randomUUID();
        UUID schoolYearId = UUID.randomUUID();
        when(classPort.findByClassId(classId)).thenReturn(Optional.of(new ClassScheduleContext(classId, etabId, schoolYearId)));
        when(subjectPort.findById(subjectId)).thenReturn(Optional.of(new SubjectScheduleInfo(subjectId, etabId, true)));
        when(schoolYearPort.findById(schoolYearId)).thenReturn(Optional.of(new SchoolYearPeriod(schoolYearId, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31))));
        when(teacherEligibilityPort.isActiveTeacherInEstablishment(any(), any())).thenReturn(true);
    }

    private Timetable slot(UUID id, TimetableStatus status, UUID replacesSlotId) {
        return new Timetable(id, classId, day, LocalTime.of(8,0), LocalTime.of(9,0), subjectId, "Math", teacherId, "S1", "P1", status, null, replacesSlotId);
    }

    @Test
    void update_refuseMatiereInactive() {
        UUID id = UUID.randomUUID();
        Timetable existing = slot(id, TimetableStatus.PLANNED, null);
        when(repo.findTimetableById(id)).thenReturn(Optional.of(existing));
        when(subjectPort.findById(subjectId)).thenReturn(Optional.of(new SubjectScheduleInfo(subjectId, UUID.randomUUID(), false)));

        assertThatThrownBy(() -> service.update(new UpdateTimetableCmd(id, classId, day, LocalTime.of(8,0), LocalTime.of(9,0), subjectId, "Math", teacherId, "S1", "P1")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("active");
        verify(repo, never()).save(any());
    }

    @Test
    void update_refuseConflit() {
        UUID id = UUID.randomUUID();
        Timetable existing = slot(id, TimetableStatus.PLANNED, null);
        when(repo.findTimetableById(id)).thenReturn(Optional.of(existing));
        Timetable conflicting = new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(8,30), LocalTime.of(9,30), UUID.randomUUID(), "Fr", teacherId, "S1", "P1", TimetableStatus.PLANNED, null, null);
        when(repo.findByClassIdAndDayDateOrderByStartTimeAsc(classId, day)).thenReturn(List.of(conflicting));

        assertThatThrownBy(() -> service.update(new UpdateTimetableCmd(id, classId, day, LocalTime.of(8,0), LocalTime.of(9,0), subjectId, "Math", teacherId, "S1", "P1")))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Conflit");
        verify(repo, never()).save(any());
    }

    @Test
    void delete_movedAvecRemplacant_refuse409() {
        UUID id = UUID.randomUUID();
        Timetable moved = slot(id, TimetableStatus.MOVED, null);
        Timetable replacement = slot(UUID.randomUUID(), TimetableStatus.PLANNED, id);
        when(repo.findTimetableById(id)).thenReturn(Optional.of(moved));
        when(repo.findByReplacesSlotId(id)).thenReturn(Optional.of(replacement));

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("deplace");
        verify(repo, never()).deleteById(any());
    }

    @Test
    void delete_remplacant_restaureOriginal() {
        UUID originalId = UUID.randomUUID();
        UUID replacementId = UUID.randomUUID();
        Timetable original = slot(originalId, TimetableStatus.MOVED, null);
        Timetable replacement = slot(replacementId, TimetableStatus.PLANNED, originalId);
        when(repo.findTimetableById(replacementId)).thenReturn(Optional.of(replacement));
        when(repo.findTimetableById(originalId)).thenReturn(Optional.of(original));

        service.delete(replacementId);

        verify(repo).deleteById(replacementId);
        ArgumentCaptor<Timetable> captor = ArgumentCaptor.forClass(Timetable.class);
        verify(repo).save(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(originalId);
        assertThat(captor.getValue().status()).isEqualTo(TimetableStatus.PLANNED);
    }

    @Test
    void delete_remplacant_conflitSurRestauration_refuse() {
        UUID originalId = UUID.randomUUID();
        UUID replacementId = UUID.randomUUID();
        Timetable original = slot(originalId, TimetableStatus.MOVED, null);
        Timetable replacement = slot(replacementId, TimetableStatus.PLANNED, originalId);
        Timetable blocking = new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(8,30), LocalTime.of(9,30), UUID.randomUUID(), "Fr", teacherId, "S1", "P1", TimetableStatus.PLANNED, null, null);
        when(repo.findTimetableById(replacementId)).thenReturn(Optional.of(replacement));
        when(repo.findTimetableById(originalId)).thenReturn(Optional.of(original));
        when(repo.findByClassIdAndDayDateOrderByStartTimeAsc(classId, day)).thenReturn(List.of(blocking));

        assertThatThrownBy(() -> service.delete(replacementId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Conflit");
        verify(repo, never()).deleteById(any());
        verify(repo, never()).save(any());
    }

    @Test
    void cancel_marqueAnnule() {
        UUID id = UUID.randomUUID();
        when(repo.findTimetableById(id)).thenReturn(Optional.of(slot(id, TimetableStatus.PLANNED, null)));

        service.cancel(id);

        ArgumentCaptor<Timetable> captor = ArgumentCaptor.forClass(Timetable.class);
        verify(repo).save(captor.capture());
        assertThat(captor.getValue().status()).isEqualTo(TimetableStatus.CANCELLED);
    }

    @Test
    void reactivate_refuseConflit() {
        UUID id = UUID.randomUUID();
        Timetable cancelled = slot(id, TimetableStatus.CANCELLED, null);
        Timetable blocking = new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(8,0), LocalTime.of(9,0), UUID.randomUUID(), "Fr", teacherId, "S1", "P1", TimetableStatus.PLANNED, null, null);
        when(repo.findTimetableById(id)).thenReturn(Optional.of(cancelled));
        when(repo.findByClassIdAndDayDateOrderByStartTimeAsc(classId, day)).thenReturn(List.of(blocking));

        assertThatThrownBy(() -> service.reactivate(id))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Conflit");
    }

    @Test
    void move_marqueOriginalEtCreeRemplacant() {
        UUID id = UUID.randomUUID();
        UUID newId = UUID.randomUUID();
        Timetable existing = slot(id, TimetableStatus.PLANNED, null);
        when(repo.findTimetableById(id)).thenReturn(Optional.of(existing));

        service.move(new MoveTimetableCmd(id, newId, day, LocalTime.of(10,0), LocalTime.of(11,0), "S2", "P1", "Deplace"));

        ArgumentCaptor<Timetable> captor = ArgumentCaptor.forClass(Timetable.class);
        verify(repo, times(2)).save(captor.capture());
        Timetable moved = captor.getAllValues().get(0);
        Timetable replacement = captor.getAllValues().get(1);
        assertThat(moved.id()).isEqualTo(id);
        assertThat(moved.status()).isEqualTo(TimetableStatus.MOVED);
        assertThat(moved.movedNote()).isEqualTo("Deplace");
        assertThat(replacement.id()).isEqualTo(newId);
        assertThat(replacement.status()).isEqualTo(TimetableStatus.PLANNED);
        assertThat(replacement.replacesSlotId()).isEqualTo(id);
        assertThat(replacement.startTime()).isEqualTo(LocalTime.of(10,0));
        assertThat(replacement.roomId()).isEqualTo("S2");
    }

    @Test
    void move_refuseDateHorsAnneeScolaire() {
        UUID id = UUID.randomUUID();
        Timetable existing = slot(id, TimetableStatus.PLANNED, null);
        when(repo.findTimetableById(id)).thenReturn(Optional.of(existing));
        // school year mock is 2026-01-01 to 2026-12-31 from setup
        assertThatThrownBy(() -> service.move(new MoveTimetableCmd(id, UUID.randomUUID(), LocalDate.of(2027, 1, 1), LocalTime.of(10,0), LocalTime.of(11,0), "S2", "P1", null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("hors de l'année scolaire");
        verify(repo, never()).save(any());
    }

    @Test
    void move_creneauDejaDeplaceAvecRemplacant_refuse() {
        UUID id = UUID.randomUUID();
        Timetable moved = slot(id, TimetableStatus.MOVED, null);
        when(repo.findTimetableById(id)).thenReturn(Optional.of(moved));
        when(repo.findByReplacesSlotId(id)).thenReturn(Optional.of(slot(UUID.randomUUID(), TimetableStatus.PLANNED, id)));

        assertThatThrownBy(() -> service.move(new MoveTimetableCmd(id, UUID.randomUUID(), day, LocalTime.of(10,0), LocalTime.of(11,0), "S2", "P1", null)))
                .isInstanceOf(IllegalStateException.class);
        verify(repo, never()).save(any());
    }
}
