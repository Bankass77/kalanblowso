package ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.progression.infrastructure.adapter.out.persistence.jpa.entity.ProgressionCampaignJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProgressionCampaignJpaRepository extends JpaRepository<ProgressionCampaignJpaEntity, UUID> {
}
