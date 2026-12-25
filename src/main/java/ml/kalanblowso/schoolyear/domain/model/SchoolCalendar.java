package ml.kalanblowso.schoolyear.domain.model;

import java.util.UUID;

/**
 * Calendrier scolaire d'une annee.
 */
public record SchoolCalendar(
        UUID id,
        String libelle,
        boolean actif
) {
    public SchoolCalendar {
        ModelValidation.requiredId(id, "L'identifiant");
        libelle = ModelValidation.requiredText(libelle, "Le libelle");
    }
}
