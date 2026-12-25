package ml.kalanblowso.finance.infrastructure.adapter.out;

import ml.kalanblowso.finance.application.port.output.InvoiceRepository;
import ml.kalanblowso.finance.domain.model.Invoice;
import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import ml.kalanblowso.finance.domain.vo.InvoiceId;
import ml.kalanblowso.finance.infrastructure.adapter.out.persistence.jpa.entity.InvoiceEntity;
import ml.kalanblowso.finance.infrastructure.adapter.out.persistence.jpa.repository.InvoiceJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class InvoiceRepositoryAdapter implements InvoiceRepository {

    private final InvoiceJpaRepository jpaRepository;

    public InvoiceRepositoryAdapter(InvoiceJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Invoice> findById(InvoiceId id) {
        return jpaRepository.findById(id.getId()).map(InvoiceEntity::toDomaine);
    }

    @Override
    public List<Invoice> findByLearnerAndStatut(UUID learnerId, InvoiceStatus statut) {
        return jpaRepository.findByLearnerIdAndStatut(learnerId, statut).stream()
                .map(InvoiceEntity::toDomaine)
                .collect(Collectors.toList());
    }

    @Override
    public void save(Invoice invoice) {
        jpaRepository.save(new InvoiceEntity(
                invoice.id().getId(), invoice.learnerId(), invoice.amount(),
                invoice.statut(), invoice.dateEmission()
        ));
    }
}
