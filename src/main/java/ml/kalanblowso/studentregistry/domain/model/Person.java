package ml.kalanblowso.studentregistry.domain.model;

import java.util.Objects;

import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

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
