package ml.kalanblowso.examination.application.port.in;

import ml.kalanblowso.examination.application.command.CreateExamCampaignCmd;

import java.util.UUID;

public interface CreateExamCampaignUseCase {
    UUID create(CreateExamCampaignCmd cmd);
}
