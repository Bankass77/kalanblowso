package ml.kalanblowso.finance.api;

import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import ml.kalanblowso.finance.domain.vo.InvoiceId;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Vue publique d'une facture (donnees exposees via l'API REST).
 */
public record InvoiceView(
        InvoiceId id,
        UUID learnerId,
        BigDecimal amount,
        InvoiceStatus statut,
        LocalDate dateEmission
) {
}
