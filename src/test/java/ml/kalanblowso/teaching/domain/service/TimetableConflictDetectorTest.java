package ml.kalanblowso.teaching.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import ml.kalanblowso.teaching.domain.model.Timetable;
import org.junit.jupiter.api.Test;

class TimetableConflictDetectorTest {

    @Test
    void detecteConflitsClasseEnseignantSalle() {
        UUID classId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2026, 10, 1);
        Timetable existing = new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(8,0), LocalTime.of(9,0), UUID.randomUUID(), "Math", teacherId, "S1", "P1", null, null, null);
        Timetable candidate = new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(8,30), LocalTime.of(9,30), UUID.randomUUID(), "Fr", teacherId, "S1", "P1", null, null, null);

        List<String> conflicts = TimetableConflictDetector.conflicts(candidate, List.of(existing), List.of(existing), List.of(existing));

        assertThat(conflicts).hasSize(3);
        assertThat(conflicts).anyMatch(c -> c.contains("classe"));
        assertThat(conflicts).anyMatch(c -> c.contains("enseignant"));
        assertThat(conflicts).anyMatch(c -> c.contains("salle"));
    }

    @Test
    void pasDeConflitQuandCreneauxDisjoints() {
        UUID classId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2026, 10, 1);
        Timetable existing = new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(8,0), LocalTime.of(9,0), UUID.randomUUID(), "Math", teacherId, "S1", "P1", null, null, null);
        Timetable candidate = new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(9,0), LocalTime.of(10,0), UUID.randomUUID(), "Fr", teacherId, "S1", "P1", null, null, null);

        List<String> conflicts = TimetableConflictDetector.conflicts(candidate, List.of(existing), List.of(existing), List.of(existing));

        assertThat(conflicts).isEmpty();
    }

    @Test
    void modificationSansConflitAvecSoiMeme() {
        UUID classId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2026, 10, 1);
        UUID id = UUID.randomUUID();
        Timetable existing = new Timetable(id, classId, day, LocalTime.of(8,0), LocalTime.of(9,0), subjectId, "Math", teacherId, "S1", "P1", null, null, null);
        Timetable candidate = new Timetable(id, classId, day, LocalTime.of(8,0), LocalTime.of(9,0), subjectId, "Math", teacherId, "S1", "P1", null, null, null);

        List<String> conflicts = TimetableConflictDetector.conflicts(candidate, List.of(existing), List.of(existing), List.of(existing));

        assertThat(conflicts).isEmpty();
    }

    @Test
    void coursAnnuleNEmpechePasRemplacementSurMemeCreneau() {
        UUID classId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2026, 10, 1);
        Timetable cancelled = new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(8,0), LocalTime.of(9,0), UUID.randomUUID(), "Math", teacherId, "S1", "P1", ml.kalanblowso.teaching.domain.model.TimetableStatus.CANCELLED, null, null);
        Timetable candidate = new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(8,0), LocalTime.of(9,0), UUID.randomUUID(), "Fr", teacherId, "S1", "P1", null, null, null);

        List<String> conflicts = TimetableConflictDetector.conflicts(candidate, List.of(cancelled), List.of(cancelled), List.of(cancelled));

        assertThat(conflicts).isEmpty();
    }

    @Test
    void coursDeplaceNEmpechePasNouveauCreneau() {
        UUID classId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        LocalDate day = LocalDate.of(2026, 10, 1);
        Timetable moved = new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(8,0), LocalTime.of(9,0), UUID.randomUUID(), "Math", teacherId, "S1", "P1", ml.kalanblowso.teaching.domain.model.TimetableStatus.MOVED, null, null);
        Timetable candidate = new Timetable(UUID.randomUUID(), classId, day, LocalTime.of(8,0), LocalTime.of(9,0), UUID.randomUUID(), "Fr", teacherId, "S1", "P1", null, null, null);

        List<String> conflicts = TimetableConflictDetector.conflicts(candidate, List.of(moved), List.of(moved), List.of(moved));

        assertThat(conflicts).isEmpty();
    }
}
