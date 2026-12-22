package ml.kalanblowso.finance.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import ml.kalanblowso.finance.infrastructure.adapter.out.persistence.jpa.entity.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InvoiceJpaRepository extends JpaRepository<InvoiceEntity, UUID> {
    List<InvoiceEntity> findByLearnerIdAndStatut(UUID learnerId, InvoiceStatus statut);
}
