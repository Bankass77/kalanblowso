package ml.kalanblowso.finance.api;

import ml.kalanblowso.finance.domain.vo.InvoiceId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Facade publique du module finance.
 */
public interface FinanceFacade {
    Optional<InvoiceView> findInvoice(InvoiceId id);

    List<InvoiceView> findUnpaidInvoicesForLearner(UUID learnerId);
}
