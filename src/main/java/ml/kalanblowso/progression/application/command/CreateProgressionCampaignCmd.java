package ml.kalanblowso.progression.application.command;

import java.util.UUID;

public record CreateProgressionCampaignCmd(
        UUID id,
        String periodId,
        String establishmentId
) {
}
