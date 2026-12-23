package ml.kalanblowso.assessment.domain.model;

import ml.kalanblowso.assessment.domain.vo.EvaluationId;

import java.util.Objects;
import java.util.UUID;

/**
 * Evaluation portee par une classe/groupe sur une matiere et une periode.
 */
public record Evaluation(
        EvaluationId id,
        String classId,
        String subjectId,
        String periodId
) {
    public Evaluation {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(classId, "L'identifiant classe est obligatoire");
        Objects.requireNonNull(subjectId, "L'identifiant matiere est obligatoire");
        Objects.requireNonNull(periodId, "L'identifiant periode est obligatoire");
    }
}
