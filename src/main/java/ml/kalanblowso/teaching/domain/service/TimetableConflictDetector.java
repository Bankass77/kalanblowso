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
            if (overlaps(candidate, other)) {
                conflicts.add("Conflit classe: la classe a déjà une séance sur ce créneau.");
                break;
            }
        }
        if (candidate.teacherId() != null) {
            for (Timetable other : sameTeacher) {
                if (overlaps(candidate, other)) {
                    conflicts.add("Conflit enseignant: l'enseignant est déjà affecté sur ce créneau.");
                    break;
                }
            }
        }
        for (Timetable other : sameRoom) {
            if (overlaps(candidate, other)) {
                conflicts.add("Conflit salle: la salle est déjà réservée sur ce créneau.");
                break;
            }
        }
        return conflicts;
    }

    static boolean overlaps(Timetable a, Timetable b) {
        if (!Objects.equals(a.dayDate(), b.dayDate())) return false;
        if (Objects.equals(a.id(), b.id())) return false;
        return a.startTime().isBefore(b.endTime()) && b.startTime().isBefore(a.endTime());
    }
}
