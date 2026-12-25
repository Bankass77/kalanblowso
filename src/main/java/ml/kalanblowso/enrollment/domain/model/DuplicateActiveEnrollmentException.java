package ml.kalanblowso.enrollment.domain.model;

/**
 * Une inscription active existe deja pour ce couple (apprenant, annee scolaire).
 * Règle d'unicite cote serveur (pas seulement en IHM).
 */
public class DuplicateActiveEnrollmentException extends IllegalArgumentException {

    public DuplicateActiveEnrollmentException(String message) {
        super(message);
    }
}
