package ml.kalanblowso.organization.domain.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Période de validité métier semi-ouverte : [debut, fin[.
 * Une fin nulle représente une période sans borne supérieure.
 */
public record PeriodeValidite(LocalDate debut, LocalDate fin) {
    public PeriodeValidite {
        Objects.requireNonNull(debut, "La date de début est obligatoire");
        if (fin != null && !fin.isAfter(debut)) {
            throw new IllegalArgumentException("La fin doit être strictement postérieure au début");
        }
    }

    public boolean contient(LocalDate date) {
        Objects.requireNonNull(date, "La date est obligatoire");
        return !date.isBefore(debut) && (fin == null || date.isBefore(fin));
    }

    public boolean chevauche(PeriodeValidite autre) {
        Objects.requireNonNull(autre, "L'autre période est obligatoire");
        boolean thisBeforeOtherEnds = autre.fin == null || debut.isBefore(autre.fin);
        boolean otherBeforeThisEnds = fin == null || autre.debut.isBefore(fin);
        return thisBeforeOtherEnds && otherBeforeThisEnds;
    }
}
