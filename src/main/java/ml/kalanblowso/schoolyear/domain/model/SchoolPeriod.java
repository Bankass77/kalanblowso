package ml.kalanblowso.schoolyear.domain.model;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Periode scolaire (trimestre, semestre) d'une annee.
 */
public record SchoolPeriod(
        UUID id,
        String libelle,
        LocalDate dateDebut,
        LocalDate dateFin,
        boolean actif
) {
    public SchoolPeriod {
        ModelValidation.requiredId(id, "L'identifiant de la periode");
        libelle = ModelValidation.requiredText(libelle, "Le libelle");
        if (dateDebut == null || dateFin == null || !dateDebut.isBefore(dateFin)) {
            throw new IllegalArgumentException("La date de debut doit preceder la date de fin");
        }
    }
}
