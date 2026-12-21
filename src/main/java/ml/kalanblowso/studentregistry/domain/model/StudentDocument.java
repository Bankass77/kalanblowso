package ml.kalanblowso.studentregistry.domain.model;

import java.util.Objects;
import ml.kalanblowso.studentregistry.domain.vo.LearnerId;

/**
 * Document justificatif d'un apprenant.
 */
public record StudentDocument(
        java.util.UUID id,
        LearnerId learnerId,
        String type,
        String cheminStockage,
        boolean confidentiel
) {
    public StudentDocument {
        Objects.requireNonNull(learnerId, "L'identifiant apprenant est obligatoire");
        Objects.requireNonNull(type, "Le type de document est obligatoire");
        Objects.requireNonNull(cheminStockage, "Le chemin de stockage est obligatoire");
    }
}
