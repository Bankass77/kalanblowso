package ml.kalanblowso.teaching.domain.model;

import ml.kalanblowso.teaching.domain.vo.TeacherId;

import java.util.Objects;

/**
 * Seance d'enseignement liee a une classe, une matiere et un enseignant sur une periode.
 */
public record TeachingSession(
        TeacherId teacherId,
        String classId,
        String period,
        String subjectId,
        String roomId
) {
    public TeachingSession {
        Objects.requireNonNull(teacherId, "L'identifiant enseignant est obligatoire");
        Objects.requireNonNull(classId, "L'identifiant classe est obligatoire");
        Objects.requireNonNull(period, "La periode est obligatoire");
        Objects.requireNonNull(subjectId, "L'identifiant matiere est obligatoire");
        Objects.requireNonNull(roomId, "L'identifiant salle est obligatoire");
    }
}
