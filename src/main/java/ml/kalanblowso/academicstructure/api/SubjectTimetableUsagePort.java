package ml.kalanblowso.academicstructure.api;

import java.util.UUID;

/**
 * Contrat de vérification d'usage d'une matière par les créneaux d'emploi du temps.
 * Implémenté par le module teaching.
 */
public interface SubjectTimetableUsagePort {
    boolean isUsedByTimetable(UUID subjectId);
}
