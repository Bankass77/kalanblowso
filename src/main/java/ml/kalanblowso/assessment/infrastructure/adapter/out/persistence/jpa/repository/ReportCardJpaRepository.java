package ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.assessment.infrastructure.adapter.out.persistence.jpa.entity.ReportCardJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ReportCardJpaRepository extends JpaRepository<ReportCardJpaEntity, UUID> {
}
