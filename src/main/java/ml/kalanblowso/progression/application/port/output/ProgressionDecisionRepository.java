package ml.kalanblowso.progression.application.port.output;

import ml.kalanblowso.progression.domain.model.ProgressionDecision;

import java.util.Optional;
import java.util.UUID;

public interface ProgressionDecisionRepository {
    Optional<ProgressionDecision> findById(UUID id);
    boolean existsById(UUID id);
    void save(ProgressionDecision decision);
}
