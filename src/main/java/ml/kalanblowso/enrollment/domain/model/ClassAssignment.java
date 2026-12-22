package ml.kalanblowso.enrollment.domain.model;

import ml.kalanblowso.enrollment.domain.model.ModelValidation;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Affectation d'une inscription a une classe.
 */
public record ClassAssignment(
        UUID id,
        UUID enrollmentId,
        UUID schoolClassId,
        LocalDate dateDebut,
        LocalDate dateFin,
        boolean actif
) {
    public ClassAssignment {
        ModelValidation.requiredId(id, "L'identifiant");
        enrollmentId = ModelValidation.requiredId(enrollmentId, "L'inscription");
        schoolClassId = ModelValidation.requiredId(schoolClassId, "La classe");
        dateDebut = Objects.requireNonNull(dateDebut, "La date de debut est obligatoire");
    }
}
