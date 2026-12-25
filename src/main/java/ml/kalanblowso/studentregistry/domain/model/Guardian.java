package ml.kalanblowso.studentregistry.domain.model;

import java.util.Objects;

/**
 * Responsable legal d'un apprenant.
 */
public record Guardian(
        java.util.UUID id,
        String nom,
        String prenoms,
        String telephone,
        String email,
        boolean contactPrincipal
) {
    public Guardian {
        Objects.requireNonNull(nom, "Le nom est obligatoire");
        Objects.requireNonNull(prenoms, "Les prenoms sont obligatoires");
    }
}
