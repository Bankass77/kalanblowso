package ml.kalanblowso.finance.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.finance.infrastructure.adapter.out.persistence.jpa.entity.FeeCatalogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface FeeCatalogJpaRepository extends JpaRepository<FeeCatalogEntity, UUID> {
}
