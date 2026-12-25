package ml.kalanblowso.examination.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Inscription d'un candidat a une campagne d'examen.
 */
public record ExamRegistration(
        UUID id,
        UUID campaignId,
        String candidateId
) {
    public ExamRegistration {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(campaignId, "L'identifiant campagne est obligatoire");
        Objects.requireNonNull(candidateId, "L'identifiant candidat est obligatoire");
    }
}
