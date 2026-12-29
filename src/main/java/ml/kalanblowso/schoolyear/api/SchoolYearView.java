package ml.kalanblowso.schoolyear.api;

import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Vue publique d'une annee scolaire (donnees exposees via l'API REST).
 */
public record SchoolYearView(
        SchoolYearId id,
        UUID etablissementId,
        String libelle,
        LocalDate dateDebut,
        LocalDate dateFin,
        boolean actif,
        boolean cloturee
) {
    public String idString() {
        return id.getId().toString();
    }
}
