package ml.kalanblowso.examination.infrastructure.adapter.out;

import ml.kalanblowso.examination.application.port.output.ExamResultRepository;
import ml.kalanblowso.examination.domain.model.ExamResult;
import ml.kalanblowso.examination.infrastructure.adapter.out.persistence.jpa.entity.ExamResultJpaEntity;
import ml.kalanblowso.examination.infrastructure.adapter.out.persistence.jpa.repository.ExamResultJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class ExamResultRepositoryAdapter implements ExamResultRepository {

    private final ExamResultJpaRepository resultJpaRepository;

    public ExamResultRepositoryAdapter(ExamResultJpaRepository resultJpaRepository) {
        this.resultJpaRepository = resultJpaRepository;
    }

    @Override
    public Optional<ExamResult> findById(UUID id) {
        return resultJpaRepository.findById(id).map(ExamResultJpaEntity::toDomaine);
    }

    @Override
    public boolean existsById(UUID id) {
        return resultJpaRepository.existsById(id);
    }

    @Override
    public java.util.List<ExamResult> findByCampaignId(UUID campaignId) {
        return resultJpaRepository.findByCampaignId(campaignId).stream()
                .map(ExamResultJpaEntity::toDomaine)
                .toList();
    }

    @Override
    public void save(ExamResult result) {
        resultJpaRepository.save(new ExamResultJpaEntity(
                UUID.randomUUID(),
                result.campaignId(),
                result.candidateId(),
                result.examCode(),
                result.score()
        ));
    }
}
