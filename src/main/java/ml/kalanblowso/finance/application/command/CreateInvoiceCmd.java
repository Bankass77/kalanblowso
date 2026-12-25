package ml.kalanblowso.finance.application.command;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Commande de facturation d'une inscription.
 */
public record CreateInvoiceCmd(
        UUID learnerId,
        BigDecimal amount
) {
}
