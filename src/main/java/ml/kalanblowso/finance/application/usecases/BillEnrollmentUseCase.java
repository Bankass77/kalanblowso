package ml.kalanblowso.finance.application.usecases;

import ml.kalanblowso.finance.application.command.CreateInvoiceCmd;
import ml.kalanblowso.finance.domain.vo.InvoiceId;

/**
 * Cas d'usage de facturation d'une inscription.
 */
public interface BillEnrollmentUseCase {
    InvoiceId bill(CreateInvoiceCmd cmd);
}
