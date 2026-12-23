package ml.kalanblowso.assessment.application.command;

import ml.kalanblowso.assessment.domain.model.GradeStatus;
import java.util.UUID;

public record EnterGradeCmd(
        UUID evaluationId,
        UUID learnerId,
        Integer value,
        GradeStatus status
) {
}
