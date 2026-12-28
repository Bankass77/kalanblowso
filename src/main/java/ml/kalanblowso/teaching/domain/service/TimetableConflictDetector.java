package ml.kalanblowso.teaching.domain.service;

import ml.kalanblowso.teaching.domain.model.Timetable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Détection des conflits d'emploi du temps (règles obligatoires).
 */
public final class TimetableConflictDetector {

    private TimetableConflictDetector() {}

    public static List<String> conflicts(Timetable candidate, List<Timetable> sameClass, List<Timetable> sameTeacher, List<Timetable> sameRoom) {
        List<String> conflicts = new ArrayList<>();
        for (Timetable other : sameClass) {
            if (conflictsWith(candidate, other)) {
                conflicts.add("Conflit classe: la classe a déjà une séance sur ce créneau.");
                break;
            }
        }
        if (candidate.teacherId() != null) {
            for (Timetable other : sameTeacher) {
                if (conflictsWith(candidate, other)) {
                    conflicts.add("Conflit enseignant: l'enseignant est déjà affecté sur ce créneau.");
                    break;
                }
            }
        }
        for (Timetable other : sameRoom) {
            if (conflictsWith(candidate, other) && sameRoomId(candidate.roomId(), other.roomId())) {
                conflicts.add("Conflit salle: la salle est déjà réservée sur ce créneau.");
                break;
            }
        }
        return conflicts;
    }

    static boolean conflictsWith(Timetable candidate, Timetable other) {
        if (Objects.equals(candidate.id(), other.id())) return false;
        if (other.isCancelled() || other.isMoved()) return false;
        if (candidate.isCancelled() || candidate.isMoved()) return false;
        return overlaps(candidate, other);
    }

    static boolean sameRoomId(String a, String b) {
        if (a == null || b == null) return false;
        return a.trim().equalsIgnoreCase(b.trim());
    }

    static boolean overlaps(Timetable a, Timetable b) {
        if (!Objects.equals(a.dayDate(), b.dayDate())) return false;
        return a.startTime().isBefore(b.endTime()) && b.startTime().isBefore(a.endTime());
    }
}
