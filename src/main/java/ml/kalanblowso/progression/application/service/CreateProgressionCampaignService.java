package ml.kalanblowso.progression.application.service;

import org.springframework.stereotype.Service;

import ml.kalanblowso.progression.application.command.CreateProgressionCampaignCmd;
import ml.kalanblowso.progression.application.port.in.CreateProgressionCampaignUseCase;
import ml.kalanblowso.progression.application.port.output.ClassCouncilRepository;

import java.util.UUID;

@Service
public class CreateProgressionCampaignService implements CreateProgressionCampaignUseCase {

    private final ClassCouncilRepository councilRepository;

    public CreateProgressionCampaignService(ClassCouncilRepository councilRepository) {
        this.councilRepository = councilRepository;
    }

    @Override
    public UUID create(CreateProgressionCampaignCmd cmd) {
        // Validation and persistence would go here
        return UUID.randomUUID();
    }
}
