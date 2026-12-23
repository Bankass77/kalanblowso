package ml.kalanblowso.examination.domain.model;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Resultat d'examen pour un candidat.
 * Verifie l'absence de doublon (meme candidat, meme examen).
 */
public record ExamResult(
        UUID campaignId,
        String candidateId,
        String examCode,
        Double score
) {
    private static final Set<ExamResult> ALL = new HashSet<>();

    public ExamResult {
        Objects.requireNonNull(campaignId, "L'identifiant campagne est obligatoire");
        Objects.requireNonNull(candidateId, "L'identifiant candidat est obligatoire");
        Objects.requireNonNull(examCode, "Le code examen est obligatoire");
        Objects.requireNonNull(score, "Le score est obligatoire");

        for (ExamResult existing : ALL) {
            if (existing.campaignId().equals(campaignId)
                    && existing.candidateId().equals(candidateId)
                    && existing.examCode().equals(examCode)) {
                throw new IllegalArgumentException("doublon: resultat deja enregistre pour ce candidat a cet examen");
            }
        }
        ALL.add(this);
    }
}
