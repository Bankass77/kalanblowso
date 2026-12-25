package ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.entity.ClassCouncilJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ClassCouncilJpaRepository extends JpaRepository<ClassCouncilJpaEntity, UUID> {
    List<ClassCouncilJpaEntity> findByCampaignId(UUID campaignId);
}
