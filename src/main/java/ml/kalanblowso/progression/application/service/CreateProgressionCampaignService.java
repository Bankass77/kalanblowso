package ml.kalanblowso.progression.application.service;

import ml.kalanblowso.progression.application.command.CreateProgressionCampaignCmd;
import ml.kalanblowso.progression.application.port.in.CreateProgressionCampaignUseCase;
import ml.kalanblowso.progression.application.port.output.ClassCouncilRepository;

import java.util.UUID;

public class CreateProgressionCampaignService implements CreateProgressionCampaignUseCase {

    private final ClassCouncilRepository councilRepository;

    public CreateProgressionCampaignService(ClassCouncilRepository councilRepository) {
        this.councilRepository = councilRepository;
    }

    @Override
    public UUID create(CreateProgressionCampaignCmd cmd) {
        UUID id = UUID.randomUUID();
        // Validation and persistence would go here
        return id;
    }
}
