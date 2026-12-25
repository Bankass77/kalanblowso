package ml.kalanblowso.assessment.application.command;

import java.util.UUID;

public record GenerateReportCardCmd(
        UUID learnerId,
        String periodId
) {
}
