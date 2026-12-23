package ml.kalanblowso.examination.application.service;

import ml.kalanblowso.examination.application.command.CreateExamCampaignCmd;
import ml.kalanblowso.examination.application.port.in.CreateExamCampaignUseCase;

import java.util.UUID;

public class CreateExamCampaignService implements CreateExamCampaignUseCase {

    @Override
    public UUID create(CreateExamCampaignCmd cmd) {
        return cmd.id();
    }
}
