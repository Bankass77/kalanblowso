package ml.kalanblowso.examination.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Centre d'examen.
 */
public record ExamCenter(
        UUID id,
        String name,
        String address
) {
    public ExamCenter {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(name, "Le nom est obligatoire");
        Objects.requireNonNull(address, "L'adresse est obligatoire");
    }
}
