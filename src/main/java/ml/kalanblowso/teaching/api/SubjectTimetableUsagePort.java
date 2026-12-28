package ml.kalanblowso.teaching.api;

import java.util.UUID;

/**
 * Port de lecture cross-module : indique si une matière est référencée
 * par au moins un créneau d'emploi du temps (module teaching).
 * Permet à academicstructure de refuser une suppression sans dépendre
 * directement du module teaching.
 */
public interface SubjectTimetableUsagePort {

    boolean isUsedByTimetable(UUID subjectId);
}
