package ml.kalanblowso.examination.application.command;

import java.util.UUID;

public record CreateExamCampaignCmd(
        UUID id,
        String name,
        String periodId
) {
}
