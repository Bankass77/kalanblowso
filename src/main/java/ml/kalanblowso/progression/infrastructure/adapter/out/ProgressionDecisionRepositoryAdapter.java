package ml.kalanblowso.progression.infrastructure.adapter.out;

import ml.kalanblowso.progression.application.port.output.ProgressionDecisionRepository;
import ml.kalanblowso.progression.domain.model.ProgressionDecision;
import ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.entity.ProgressionDecisionJpaEntity;
import ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.repository.ProgressionDecisionJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class ProgressionDecisionRepositoryAdapter implements ProgressionDecisionRepository {

    private final ProgressionDecisionJpaRepository progressionDecisionJpaRepository;

    public ProgressionDecisionRepositoryAdapter(ProgressionDecisionJpaRepository progressionDecisionJpaRepository) {
        this.progressionDecisionJpaRepository = progressionDecisionJpaRepository;
    }

    @Override
    public Optional<ProgressionDecision> findById(UUID id) {
        return progressionDecisionJpaRepository.findById(id).map(ProgressionDecisionJpaEntity::toDomaine);
    }

    @Override
    public boolean existsById(UUID id) {
        return progressionDecisionJpaRepository.existsById(id);
    }

    @Override
    public java.util.List<ProgressionDecision> findByClassCouncilId(java.util.UUID classCouncilId) {
        return progressionDecisionJpaRepository.findByClassCouncilId(classCouncilId).stream()
                .map(ProgressionDecisionJpaEntity::toDomaine)
                .toList();
    }

    @Override
    public void save(ProgressionDecision decision) {
        progressionDecisionJpaRepository.save(new ProgressionDecisionJpaEntity(
                decision.id(),
                decision.classCouncilId(),
                decision.learnerId(),
                decision.status()
        ));
    }
}
