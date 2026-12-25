package ml.kalanblowso.assessment.domain.model;

import ml.kalanblowso.assessment.domain.vo.EvaluationId;
import ml.kalanblowso.assessment.domain.vo.GradeId;

import java.util.Objects;
import java.util.UUID;

/**
 * Note ou statut d'evaluation pour un apprenant.
 * Une valeur numerique est requise sauf si le statut est ABSENT, DISPENSE ou NON_EVALUÉ.
 */
public record Grade(
        GradeId id,
        EvaluationId evaluationId,
        UUID learnerId,
        Integer value,
        GradeStatus status,
        GradingScale scale
) {
    public Grade {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(evaluationId, "L'identifiant d'evaluation est obligatoire");
        Objects.requireNonNull(learnerId, "L'identifiant apprenant est obligatoire");
        Objects.requireNonNull(status, "Le statut est obligatoire");
        Objects.requireNonNull(scale, "Le barème est obligatoire");

        if (status == GradeStatus.NORMAL) {
            if (value == null) {
                throw new IllegalArgumentException("Une note normale requiert une valeur numerique");
            }
            if (!scale.contains(value)) {
                throw new IllegalArgumentException("hors echelle : " + value + " n'est pas dans [" + scale.min() + ", " + scale.max() + "]");
            }
        }
    }
}
