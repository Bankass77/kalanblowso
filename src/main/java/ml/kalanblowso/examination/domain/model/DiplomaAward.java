package ml.kalanblowso.examination.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Diplome attribue a un candidat.
 */
public record DiplomaAward(
        UUID id,
        String candidateId,
        String diplomaType,
        UUID examResultId
) {
    public DiplomaAward {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(candidateId, "L'identifiant candidat est obligatoire");
        Objects.requireNonNull(diplomaType, "Le type de diplome est obligatoire");
        Objects.requireNonNull(examResultId, "L'identifiant resultat est obligatoire");
    }
}
