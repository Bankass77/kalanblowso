package ml.kalanblowso.educationreference.api;

import java.util.UUID;

/**
 * Vue publique d'un niveau scolaire.
 */
public record StudyLevelView(
        UUID id,
        String libelle,
        int ordre,
        boolean actif
) {
}
