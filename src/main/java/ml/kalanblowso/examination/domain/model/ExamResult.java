package ml.kalanblowso.examination.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Resultat d'examen pour un candidat.
 * La prevention des doublons (meme candidat, meme examen) releve d'une
 * contrainte d'unicite en base / du service, pas d'un etat statique du record.
 */
public record ExamResult(
        UUID campaignId,
        String candidateId,
        String examCode,
        Double score
) {
    public ExamResult {
        Objects.requireNonNull(campaignId, "L'identifiant campagne est obligatoire");
        Objects.requireNonNull(candidateId, "L'identifiant candidat est obligatoire");
        Objects.requireNonNull(examCode, "Le code examen est obligatoire");
        Objects.requireNonNull(score, "Le score est obligatoire");
    }
}
