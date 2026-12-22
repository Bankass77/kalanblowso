package ml.kalanblowso.finance.domain.model;

import ml.kalanblowso.finance.domain.vo.InvoiceId;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Agrégat Facture liee a une inscription (identifiant externe de l'apprenant).
 */
public record Invoice(
        InvoiceId id,
        UUID learnerId,
        BigDecimal amount,
        InvoiceStatus statut,
        LocalDate dateEmission
) {
    public Invoice {
        ModelValidation.requiredId(id, "L'identifiant");
        learnerId = ModelValidation.requiredId(learnerId, "L'apprenant");
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit etre positif");
        }
        statut = ModelValidation.requiredId(statut, "Le statut");
        dateEmission = Objects.requireNonNull(dateEmission, "La date d'emission est obligatoire");
    }
}
