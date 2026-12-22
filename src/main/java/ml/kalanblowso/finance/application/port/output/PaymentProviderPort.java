package ml.kalanblowso.finance.application.port.output;

import java.math.BigDecimal;

import ml.kalanblowso.finance.domain.model.PaymentChannel;

import java.util.UUID;

/**
 * Port d'abstraction vers un fournisseur de paiement (Orange Money, Moov Money, ...).
 * L'envoi externe ne bloque pas la transaction metier.
 */
public interface PaymentProviderPort {
    String demandePaiement(UUID invoiceId, BigDecimal amount, PaymentChannel channel);

    void notifierPaiement(UUID invoiceId, String referenceExterne, boolean reussi);
}
