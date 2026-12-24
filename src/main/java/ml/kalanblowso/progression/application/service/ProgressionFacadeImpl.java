package ml.kalanblowso.progression.application.service;

import ml.kalanblowso.progression.api.ProgressionDecisionView;
import ml.kalanblowso.progression.api.ProgressionFacade;
import ml.kalanblowso.progression.application.port.output.ClassCouncilRepository;
import ml.kalanblowso.progression.application.port.output.ProgressionDecisionRepository;
import ml.kalanblowso.progression.domain.model.ClassCouncil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProgressionFacadeImpl implements ProgressionFacade {

    private final ClassCouncilRepository classCouncilRepository;
    private final ProgressionDecisionRepository progressionDecisionRepository;

    public ProgressionFacadeImpl(ClassCouncilRepository classCouncilRepository,
                                 ProgressionDecisionRepository progressionDecisionRepository) {
        this.classCouncilRepository = classCouncilRepository;
        this.progressionDecisionRepository = progressionDecisionRepository;
    }

    @Override
    public Optional<List<ProgressionDecisionView>> findDecisions(UUID campaignId) {
        List<ProgressionDecisionView> views = classCouncilRepository.findByCampaignId(campaignId).stream()
                .flatMap(council -> progressionDecisionRepository.findByClassCouncilId(council.id()).stream())
                .map(decision -> new ProgressionDecisionView(
                        decision.id().toString(),
                        decision.learnerId(),
                        decision.status().name()))
                .toList();
        return Optional.of(views);
    }
}
