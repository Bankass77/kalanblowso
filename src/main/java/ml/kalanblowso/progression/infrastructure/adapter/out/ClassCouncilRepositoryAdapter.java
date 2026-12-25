package ml.kalanblowso.progression.infrastructure.adapter.out;

import ml.kalanblowso.progression.application.port.output.ClassCouncilRepository;
import ml.kalanblowso.progression.domain.model.ClassCouncil;
import ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.entity.ClassCouncilJpaEntity;
import ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.repository.ClassCouncilJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class ClassCouncilRepositoryAdapter implements ClassCouncilRepository {

    private final ClassCouncilJpaRepository classCouncilJpaRepository;

    public ClassCouncilRepositoryAdapter(ClassCouncilJpaRepository classCouncilJpaRepository) {
        this.classCouncilJpaRepository = classCouncilJpaRepository;
    }

    @Override
    public Optional<ClassCouncil> findById(UUID id) {
        return classCouncilJpaRepository.findById(id).map(ClassCouncilJpaEntity::toDomaine);
    }

    @Override
    public boolean existsById(UUID id) {
        return classCouncilJpaRepository.existsById(id);
    }

    @Override
    public void save(ClassCouncil council) {
        classCouncilJpaRepository.save(new ClassCouncilJpaEntity(
                council.id(),
                council.classId(),
                council.periodId(),
                council.campaignId()
        ));
    }

    @Override
    public java.util.List<ClassCouncil> findByCampaignId(java.util.UUID campaignId) {
        return classCouncilJpaRepository.findByCampaignId(campaignId).stream()
                .map(ClassCouncilJpaEntity::toDomaine)
                .toList();
    }
}
