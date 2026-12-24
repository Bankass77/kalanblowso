package ml.kalanblowso.reporting.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.reporting.infrastructure.adapter.out.persistence.jpa.entity.ReportReadModelJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReportReadModelJpaRepository extends JpaRepository<ReportReadModelJpaEntity, UUID> {
    List<ReportReadModelJpaEntity> findByKindAndScopeId(String kind, String scopeId);
    void deleteByKindAndScopeId(String kind, String scopeId);
}
