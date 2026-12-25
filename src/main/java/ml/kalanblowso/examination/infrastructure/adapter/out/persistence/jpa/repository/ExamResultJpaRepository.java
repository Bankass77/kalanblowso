package ml.kalanblowso.examination.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.examination.infrastructure.adapter.out.persistence.jpa.entity.ExamResultJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ExamResultJpaRepository extends JpaRepository<ExamResultJpaEntity, UUID> {
    List<ExamResultJpaEntity> findByCampaignId(UUID campaignId);
}
