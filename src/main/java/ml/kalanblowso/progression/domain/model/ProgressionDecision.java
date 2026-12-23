package ml.kalanblowso.progression.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Decision de passage, redoublement ou orientation prise par un conseil de classe.
 * Requiert une validation humaine explicite (pas de decision automatique implicite).
 */
public record ProgressionDecision(
        UUID id,
        UUID classCouncilId,
        String learnerId,
        ProgressionDecisionStatus status
) {
    public ProgressionDecision {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(classCouncilId, "L'identifiant conseil de classe est obligatoire");
        Objects.requireNonNull(learnerId, "L'identifiant apprenant est obligatoire");
        Objects.requireNonNull(status, "Le statut est obligatoire");

        if (status == ProgressionDecisionStatus.APPROVED) {
            throw new IllegalArgumentException("validation humaine requise pour une approbation");
        }
    }
}
