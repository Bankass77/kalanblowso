package ml.kalanblowso.progression.application.port.output;

import ml.kalanblowso.progression.domain.model.ProgressionDecision;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProgressionDecisionRepository {
    Optional<ProgressionDecision> findById(UUID id);
    boolean existsById(UUID id);
    void save(ProgressionDecision decision);
    List<ProgressionDecision> findByClassCouncilId(UUID classCouncilId);
}
