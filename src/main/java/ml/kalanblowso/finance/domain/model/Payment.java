package ml.kalanblowso.finance.domain.model;

import ml.kalanblowso.finance.domain.model.ModelValidation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Paiement d'une facture via un canal de paiement.
 */
public record Payment(
        UUID id,
        UUID invoiceId,
        BigDecimal amount,
        PaymentChannel channel,
        LocalDate datePaiement,
        String reference
) {
    public Payment {
        ModelValidation.requiredId(id, "L'identifiant");
        invoiceId = ModelValidation.requiredId(invoiceId, "La facture");
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit etre positif");
        }
        channel = ModelValidation.requiredId(channel, "Le canal");
        datePaiement = Objects.requireNonNull(datePaiement, "La date de paiement est obligatoire");
        reference = ModelValidation.requiredText(reference, "La reference");
    }
}
