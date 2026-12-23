package ml.kalanblowso.progression.api;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProgressionFacade {
    Optional<List<ProgressionDecisionView>> findDecisions(UUID campaignId);
}
