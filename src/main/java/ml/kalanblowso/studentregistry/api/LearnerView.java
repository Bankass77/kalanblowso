package ml.kalanblowso.studentregistry.api;

import java.util.UUID;

/**
 * Vue publique d'un apprenant.
 */
public record LearnerView(
        UUID id,
        String matricule,
        boolean actif
) {
}
