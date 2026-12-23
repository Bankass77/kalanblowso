package ml.kalanblowso.teaching.domain.model;

import ml.kalanblowso.teaching.domain.vo.TeacherId;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Affectation d'un enseignant a une classe sur une periode donnee.
 * Verifie l'absence de conflit (meme enseignant, meme periode, classe differente).
 */
public record TeacherAssignment(
        TeacherId teacherId,
        String classId,
        String period,
        String subjectId
) {
    private static final Set<TeacherAssignment> ALL = new HashSet<>();

    public TeacherAssignment {
        Objects.requireNonNull(teacherId, "L'identifiant enseignant est obligatoire");
        for (TeacherAssignment existing : ALL) {
            if (existing.teacherId().equals(teacherId)
                    && existing.period().equals(period)
                    && !existing.classId().equals(classId)) {
                throw new IllegalStateException("conflit d'affectation : l'enseignant " + teacherId
                        + " est deja affecte a la classe " + existing.classId()
                        + " sur la periode " + period);
            }
        }
        ALL.add(this);
    }
}
