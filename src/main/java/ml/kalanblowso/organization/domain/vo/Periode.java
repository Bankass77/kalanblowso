package ml.kalanblowso.organization.domain.vo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Valeur objet représentant une période de temps bornée par une date de début et une date de fin.
 * Immuable.
 */
public final class Periode {

    private final LocalDate dateDebut;
    private final LocalDate dateFin;

    private Periode(LocalDate dateDebut, LocalDate dateFin) {
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
    }

    public static Periode of(LocalDate dateDebut, LocalDate dateFin) {
        Objects.requireNonNull(dateDebut, "La date de début est obligatoire");
        Objects.requireNonNull(dateFin, "La date de fin est obligatoire");
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit être postérieure ou égale à la date de début");
        }
        return new Periode(dateDebut, dateFin);
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    /**
     * Vérifie si une date donnée est incluse dans cette période (bornes incluses).
     */
    public boolean contient(LocalDate date) {
        Objects.requireNonNull(date, "La date est obligatoire");
        return !date.isBefore(dateDebut) && !date.isAfter(dateFin);
    }

    /**
     * Vérifie si cette période chevauche une autre période.
     */
    public boolean chevauche(Periode autre) {
        Objects.requireNonNull(autre, "L'autre période est obligatoire");
        return !dateFin.isBefore(autre.dateDebut) && !autre.dateFin.isBefore(dateDebut);
    }

    /**
     * Retourne la durée de la période en jours (bornes incluses).
     */
    public long dureeEnJours() {
        return ChronoUnit.DAYS.between(dateDebut, dateFin) + 1;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Periode periode)) {
            return false;
        }
        return Objects.equals(dateDebut, periode.dateDebut) && Objects.equals(dateFin, periode.dateFin);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dateDebut, dateFin);
    }

    @Override
    public String toString() {
        return dateDebut + " - " + dateFin;
    }
}
