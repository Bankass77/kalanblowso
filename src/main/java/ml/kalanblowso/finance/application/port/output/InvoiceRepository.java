package ml.kalanblowso.finance.application.port.output;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import ml.kalanblowso.finance.domain.model.Invoice;
import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import ml.kalanblowso.finance.domain.vo.InvoiceId;

public interface InvoiceRepository {
    Optional<Invoice> findById(InvoiceId id);
    List<Invoice> findByLearnerAndStatut(UUID learnerId, InvoiceStatus statut);
    void save(Invoice invoice);
}
