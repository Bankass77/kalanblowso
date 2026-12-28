package ml.kalanblowso.identityaccess.api;

import java.util.Optional;
import java.util.UUID;

/**
 * Résout l'établissement courant d'un apprenant (pour contrôle de périmètre).
 */
public interface LearnerEstablishmentPort {
    Optional<UUID> findEstablishmentIdForLearner(UUID learnerId);
}
