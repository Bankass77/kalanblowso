package ml.kalanblowso.teaching.domain.model;

import ml.kalanblowso.teaching.domain.vo.TeacherId;

import java.util.Objects;

/**
 * Affectation d'un enseignant a une classe sur une periode donnee.
 * La detection de conflit (meme enseignant, meme periode, classe differente)
 * requiert le repository et releve du service applicatif, pas du record domaine.
 */
public record TeacherAssignment(
        TeacherId teacherId,
        String classId,
        String period,
        String subjectId
) {
    public TeacherAssignment {
        Objects.requireNonNull(teacherId, "L'identifiant enseignant est obligatoire");
        Objects.requireNonNull(classId, "La classe est obligatoire");
        Objects.requireNonNull(period, "La periode est obligatoire");
        Objects.requireNonNull(subjectId, "La matiere est obligatoire");
    }
}
