package ml.kalanblowso.studentregistry.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Responsable legal d'un apprenant.
 */
public record Guardian(
        UUID id,
        String nom,
        String prenoms,
        String telephone,
        String email,
        boolean contactPrincipal,
        String personRefType,
        UUID personRefId
) {
    public Guardian {
        Objects.requireNonNull(nom, "Le nom est obligatoire");
        Objects.requireNonNull(prenoms, "Les prenoms sont obligatoires");
    }

    public Guardian(UUID id, String nom, String prenoms, String telephone, String email, boolean contactPrincipal) {
        this(id, nom, prenoms, telephone, email, contactPrincipal, null, null);
    }
}
