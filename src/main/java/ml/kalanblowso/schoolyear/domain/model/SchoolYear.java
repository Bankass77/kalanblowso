package ml.kalanblowso.schoolyear.domain.model;

import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Agrégat Annee scolaire avec ses periods.
 */
public record SchoolYear(
        SchoolYearId id,
        UUID etablissementId,
        String libelle,
        LocalDate dateDebut,
        LocalDate dateFin,
        boolean actif,
        List<SchoolPeriod> periods
) {
    public SchoolYear {
        ModelValidation.requiredId(id, "L'identifiant");
        etablissementId = ModelValidation.requiredId(etablissementId, "L'etablissement");
        libelle = ModelValidation.requiredText(libelle, "Le libelle");
        if (dateDebut == null || dateFin == null || !dateDebut.isBefore(dateFin)) {
            throw new IllegalArgumentException("La date de debut doit preceder la date de fin");
        }
        List<SchoolPeriod> liste = periods == null ? List.of() : List.copyOf(periods);
        for (int i = 0; i < liste.size(); i++) {
            for (int j = i + 1; j < liste.size(); j++) {
                if (chevauchent(liste.get(i), liste.get(j))) {
                    throw new IllegalArgumentException("Les periodes se chevauchent");
                }
            }
        }
        periods = List.copyOf(liste);
    }

    /**
     * Ajoute une periode a l'annee, immutablement. Rejette tout chevauchement.
     */
    public SchoolYear ajouterPeriode(SchoolPeriod periode) {
        ModelValidation.requiredId(periode.id(), "L'identifiant de la periode");
        for (SchoolPeriod existante : periods) {
            if (chevauchent(existante, periode)) {
                throw new IllegalArgumentException("La periode chevauche une periode existante : " + periode.libelle());
            }
        }
        return new SchoolYear(
                id, etablissementId, libelle, dateDebut, dateFin, actif,
                Stream.concat(periods.stream(), Stream.of(periode)).toList()
        );
    }

    private static boolean chevauchent(SchoolPeriod a, SchoolPeriod b) {
        return a.dateDebut().isBefore(b.dateFin()) && b.dateDebut().isBefore(a.dateFin());
    }
}
