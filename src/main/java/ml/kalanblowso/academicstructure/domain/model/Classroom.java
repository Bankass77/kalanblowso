package ml.kalanblowso.academicstructure.domain.model;

/**
 * Salle physique.
 */
public record Classroom(
        java.util.UUID id,
        String code,
        String nom,
        Integer capacite,
        boolean actif
) {
    public Classroom {
        code = ModelValidation.requiredText(code, "Le code");
        nom = ModelValidation.requiredText(nom, "Le nom");
    }
}
