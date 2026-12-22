package ml.kalanblowso.finance.application.command;

import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import ml.kalanblowso.finance.domain.model.PaymentChannel;
import ml.kalanblowso.finance.domain.vo.InvoiceId;

import java.math.BigDecimal;

/**
 * Commande d'enregistrement d'un paiement sur une facture.
 */
public record RecordPaymentCmd(
        InvoiceId invoiceId,
        BigDecimal amount,
        PaymentChannel channel,
        String reference
) {
}
