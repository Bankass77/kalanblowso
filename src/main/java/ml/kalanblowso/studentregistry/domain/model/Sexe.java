package ml.kalanblowso.studentregistry.domain.model;

/**
 * Sexe pour statistiques agrégées uniquement (RGPD). Jamais exposé en liste nominative.
 */
public enum Sexe {
    F,
    M,
    NON_RENSEIGNE;

    public static Sexe ofNullable(String value) {
        if (value == null || value.isBlank()) return NON_RENSEIGNE;
        return switch (value.trim().toUpperCase()) {
            case "F", "FEMININ", "FEMALE" -> F;
            case "M", "MASCULIN", "MALE" -> M;
            default -> NON_RENSEIGNE;
        };
    }
}
