package ml.kalanblowso.finance.domain.model;

import ml.kalanblowso.finance.domain.model.ModelValidation;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

/**
 * Catalogue de frais d'un etablissement pour une annee scolaire.
 */
public record FeeCatalog(
        UUID id,
        UUID etablissementId,
        String libelle,
        BigDecimal amount,
        boolean actif
) {
    public FeeCatalog {
        ModelValidation.requiredId(id, "L'identifiant");
        etablissementId = ModelValidation.requiredId(etablissementId, "L'etablissement");
        libelle = ModelValidation.requiredText(libelle, "Le libelle");
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit etre positif");
        }
    }
}
