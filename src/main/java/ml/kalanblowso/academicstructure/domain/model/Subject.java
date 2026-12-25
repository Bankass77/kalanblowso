package ml.kalanblowso.academicstructure.domain.model;

/**
 * Matiere configuree dans un programme.
 */
public record Subject(
        java.util.UUID id,
        String code,
        String libelle,
        boolean obligatoire,
        Double coefficient
) {
    public Subject {
        code = ModelValidation.requiredText(code, "Le code");
        libelle = ModelValidation.requiredText(libelle, "Le libelle");
    }
}
