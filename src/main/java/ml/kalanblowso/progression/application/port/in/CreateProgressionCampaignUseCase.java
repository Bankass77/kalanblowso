package ml.kalanblowso.progression.application.port.in;

import ml.kalanblowso.progression.application.command.CreateProgressionCampaignCmd;

import java.util.UUID;

public interface CreateProgressionCampaignUseCase {
    UUID create(CreateProgressionCampaignCmd cmd);
}
