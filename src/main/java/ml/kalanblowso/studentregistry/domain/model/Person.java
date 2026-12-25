package ml.kalanblowso.studentregistry.domain.model;

import java.util.Objects;

/**
 * Personne civile (distincte d'un utilisateur applicatif).
 */
public record Person(
        java.util.UUID id,
        String nom,
        String prenoms
) {
    public Person {
        Objects.requireNonNull(nom, "Le nom est obligatoire");
        Objects.requireNonNull(prenoms, "Les prenoms sont obligatoires");
    }
}
