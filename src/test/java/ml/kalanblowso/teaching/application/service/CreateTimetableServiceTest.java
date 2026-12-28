package ml.kalanblowso.teaching.application.service;

import ml.kalanblowso.teaching.application.command.CreateTimetableCmd;
import ml.kalanblowso.teaching.application.port.in.CreateTimetableUseCase;
import ml.kalanblowso.teaching.application.port.output.*;
import ml.kalanblowso.teaching.domain.model.Timetable;
import ml.kalanblowso.teaching.domain.model.TimetableStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class CreateTimetableServiceTest {

    private TimetableRepository timetableRepository;
    private ClassScheduleContextPort classPort;
    private SubjectScheduleInfoPort subjectPort;
    private SchoolYearPeriodPort schoolYearPort;
    private TeacherEligibilityPort teacherEligibilityPort;
    private CreateTimetableUseCase service;

    private final UUID classId = UUID.randomUUID();
    private final UUID etabId = UUID.randomUUID();
    private final UUID schoolYearId = UUID.randomUUID();
    private final UUID subjectId = UUID.randomUUID();
    private final UUID teacherId = UUID.randomUUID();
    private final LocalDate day = LocalDate.of(2026, 9, 15);

    @BeforeEach
    void setUp() {
        timetableRepository = mock(TimetableRepository.class);
        classPort = mock(ClassScheduleContextPort.class);
        subjectPort = mock(SubjectScheduleInfoPort.class);
        schoolYearPort = mock(SchoolYearPeriodPort.class);
        teacherEligibilityPort = mock(TeacherEligibilityPort.class);
        service = new CreateTimetableService(timetableRepository, classPort, subjectPort, schoolYearPort, teacherEligibilityPort);

        when(classPort.findByClassId(classId)).thenReturn(Optional.of(new ClassScheduleContext(classId, etabId, schoolYearId)));
        when(subjectPort.findById(subjectId)).thenReturn(Optional.of(new SubjectScheduleInfo(subjectId, etabId, true)));
        when(schoolYearPort.findById(schoolYearId)).thenReturn(Optional.of(new SchoolYearPeriod(schoolYearId, LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30))));
        when(teacherEligibilityPort.isActiveTeacherInEstablishment(teacherId, etabId)).thenReturn(true);
        when(timetableRepository.findByClassIdAndDayDateOrderByStartTimeAsc(any(), any())).thenReturn(List.of());
        when(timetableRepository.findByTeacherIdAndDayDate(any(), any())).thenReturn(List.of());
        when(timetableRepository.findByRoomIdIgnoreCaseAndDayDate(any(), any())).thenReturn(List.of());
    }

    private CreateTimetableCmd cmd(UUID tid, UUID tchr, String room) {
        return new CreateTimetableCmd(tid, classId, day, LocalTime.of(8,0), LocalTime.of(9,0), subjectId, "Maths", tchr, room, "P1", TimetableStatus.PLANNED, null, null);
    }

    @Test
    void shouldSaveTimetableWhenNoConflict() {
        UUID id = UUID.randomUUID();
        UUID result = service.create(cmd(id, teacherId, "SALLE-101"));
        assertThat(result).isEqualTo(id);
        verify(timetableRepository).save(any(Timetable.class));
    }

    @Test
    void shouldDetectRoomConflict() {
        Timetable existing = new Timetable(UUID.randomUUID(), UUID.randomUUID(), day, LocalTime.of(8,30), LocalTime.of(9,30), UUID.randomUUID(), "Histoire", UUID.randomUUID(), "salle-101", "P1", TimetableStatus.PLANNED, null, null);
        when(timetableRepository.findByRoomIdIgnoreCaseAndDayDate("SALLE-101", day)).thenReturn(List.of(existing));

        assertThatThrownBy(() -> service.create(cmd(UUID.randomUUID(), teacherId, "SALLE-101")))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("Conflit salle");
        verify(timetableRepository, never()).save(any());
    }

    @Test
    void shouldRejectUnknownClass() {
        when(classPort.findByClassId(classId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.create(cmd(UUID.randomUUID(), teacherId, "S1")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Classe introuvable");
    }

    @Test
    void shouldRejectUnknownSubject() {
        when(subjectPort.findById(subjectId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.create(cmd(UUID.randomUUID(), teacherId, "S1")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Matière introuvable");
    }

    @Test
    void shouldRejectInactiveSubject() {
        when(subjectPort.findById(subjectId)).thenReturn(Optional.of(new SubjectScheduleInfo(subjectId, etabId, false)));
        assertThatThrownBy(() -> service.create(cmd(UUID.randomUUID(), teacherId, "S1")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("matière n'est pas active");
    }

    @Test
    void shouldRejectSubjectFromOtherEstablishment() {
        when(subjectPort.findById(subjectId)).thenReturn(Optional.of(new SubjectScheduleInfo(subjectId, UUID.randomUUID(), true)));
        assertThatThrownBy(() -> service.create(cmd(UUID.randomUUID(), teacherId, "S1")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("même établissement");
    }

    @Test
    void shouldRejectTeacherNotActiveInEstablishment() {
        when(teacherEligibilityPort.isActiveTeacherInEstablishment(teacherId, etabId)).thenReturn(false);
        assertThatThrownBy(() -> service.create(cmd(UUID.randomUUID(), teacherId, "S1")))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Enseignant non autorisé");
    }

    @Test
    void shouldRejectDateOutsideSchoolYear() {
        CreateTimetableCmd bad = new CreateTimetableCmd(UUID.randomUUID(), classId, LocalDate.of(2025, 1, 1), LocalTime.of(8,0), LocalTime.of(9,0), subjectId, "Maths", teacherId, "S1", "P1", TimetableStatus.PLANNED, null, null);
        assertThatThrownBy(() -> service.create(bad))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("hors de l'année scolaire");
    }

    @Test
    void shouldRejectWhenSchoolYearHasNoDates() {
        when(schoolYearPort.findById(schoolYearId)).thenReturn(Optional.of(new SchoolYearPeriod(schoolYearId, null, null)));
        assertThatThrownBy(() -> service.create(cmd(UUID.randomUUID(), teacherId, "S1")))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("n'a pas de dates de début et de fin");
    }

    @Test
    void shouldAllowNullTeacher() {
        UUID id = UUID.randomUUID();
        CreateTimetableCmd noTeacher = new CreateTimetableCmd(id, classId, day, LocalTime.of(8,0), LocalTime.of(9,0), subjectId, "Maths", null, "S1", "P1", TimetableStatus.PLANNED, null, null);
        UUID result = service.create(noTeacher);
        assertThat(result).isEqualTo(id);
        verify(teacherEligibilityPort, never()).isActiveTeacherInEstablishment(any(), any());
    }
}
