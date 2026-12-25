package ml.kalanblowso.examination.infrastructure.adapter.out;

import ml.kalanblowso.examination.application.port.output.ExamCampaignRepository;
import ml.kalanblowso.examination.domain.model.ExamCampaign;
import ml.kalanblowso.examination.infrastructure.adapter.out.persistence.jpa.entity.ExamCampaignJpaEntity;
import ml.kalanblowso.examination.infrastructure.adapter.out.persistence.jpa.repository.ExamCampaignJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class ExamCampaignRepositoryAdapter implements ExamCampaignRepository {

    private final ExamCampaignJpaRepository campaignJpaRepository;

    public ExamCampaignRepositoryAdapter(ExamCampaignJpaRepository campaignJpaRepository) {
        this.campaignJpaRepository = campaignJpaRepository;
    }

    @Override
    public Optional<ExamCampaign> findById(UUID id) {
        return campaignJpaRepository.findById(id).map(ExamCampaignJpaEntity::toDomaine);
    }

    @Override
    public boolean existsById(UUID id) {
        return campaignJpaRepository.existsById(id);
    }

    @Override
    public void save(ExamCampaign campaign) {
        campaignJpaRepository.save(new ExamCampaignJpaEntity(
                campaign.id(),
                campaign.name(),
                campaign.periodId()
        ));
    }
}
