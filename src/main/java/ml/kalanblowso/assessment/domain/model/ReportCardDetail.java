package ml.kalanblowso.assessment.domain.model;

import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.domain.vo.GradeId;

import java.util.Objects;
import java.util.UUID;

/**
 * Detail d'une note sur le bulletin d'un apprenant.
 */
public record ReportCardDetail(
        UUID id,
        GradeId gradeId,
        EvaluationId evaluationId,
        String subjectName,
        Integer value,
        GradeStatus status
) {
    public ReportCardDetail {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(gradeId, "L'identifiant note est obligatoire");
        Objects.requireNonNull(evaluationId, "L'identifiant evaluation est obligatoire");
        Objects.requireNonNull(subjectName, "Le nom matiere est obligatoire");
    }
}
