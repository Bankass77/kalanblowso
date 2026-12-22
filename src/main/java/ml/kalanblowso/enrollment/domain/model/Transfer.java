package ml.kalanblowso.enrollment.domain.model;

import ml.kalanblowso.enrollment.domain.model.ModelValidation;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Transfert d'une inscription d'un etablissement vers un autre.
 */
public record Transfer(
        UUID id,
        UUID enrollmentId,
        UUID etablissementOrigineId,
        UUID etablissementDestinationId,
        LocalDate dateTransfert,
        String motif
) {
    public Transfer {
        ModelValidation.requiredId(id, "L'identifiant");
        enrollmentId = ModelValidation.requiredId(enrollmentId, "L'inscription");
        etablissementOrigineId = ModelValidation.requiredId(etablissementOrigineId, "L'etablissement d'origine");
        etablissementDestinationId = ModelValidation.requiredId(etablissementDestinationId, "L'etablissement de destination");
        dateTransfert = Objects.requireNonNull(dateTransfert, "La date de transfert est obligatoire");
        motif = ModelValidation.requiredText(motif, "Le motif");
    }
}
