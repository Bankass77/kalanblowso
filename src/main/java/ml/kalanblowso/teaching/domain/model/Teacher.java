package ml.kalanblowso.teaching.domain.model;

import ml.kalanblowso.teaching.domain.vo.TeacherId;

import java.util.Objects;

/**
 * Enseignant affectable a des classes et des matieres.
 */
public record Teacher(
        TeacherId id,
        String nom,
        String prenoms,
        String email
) {
    public Teacher {
        Objects.requireNonNull(id, "L'identifiant enseignant est obligatoire");
        Objects.requireNonNull(nom, "Le nom est obligatoire");
        Objects.requireNonNull(prenoms, "Les prenoms sont obligatoires");
        Objects.requireNonNull(email, "L'email est obligatoire");
    }
}
