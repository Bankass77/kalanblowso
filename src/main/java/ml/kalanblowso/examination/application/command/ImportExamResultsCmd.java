package ml.kalanblowso.examination.application.command;

import java.util.UUID;

public record ImportExamResultsCmd(
        UUID campaignId,
        String candidateId,
        String examCode,
        Double score
) {
}
