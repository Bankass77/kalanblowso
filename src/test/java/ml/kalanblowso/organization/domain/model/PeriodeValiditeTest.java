package ml.kalanblowso.organization.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PeriodeValiditeTest {

    @Test
    void devraitContenirUneDateDansLaPeriode() {
        PeriodeValidite periode = new PeriodeValidite(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertThat(periode.contient(LocalDate.of(2026, 6, 15))).isTrue();
    }

    @Test
    void devraitContenirLaDateDebut() {
        PeriodeValidite periode = new PeriodeValidite(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertThat(periode.contient(LocalDate.of(2026, 1, 1))).isTrue();
    }

    @Test
    void neDevraitPasContenirLaDateFinBorneOuverte() {
        PeriodeValidite periode = new PeriodeValidite(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertThat(periode.contient(LocalDate.of(2026, 12, 31))).isFalse();
    }

    @Test
    void devraitRejeterUneDateEnDebutAvantLaPeriode() {
        PeriodeValidite periode = new PeriodeValidite(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertThat(periode.contient(LocalDate.of(2025, 12, 31))).isFalse();
    }

    @Test
    void deuxPeriodesQuiSeChevauchent() {
        PeriodeValidite a = new PeriodeValidite(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 6, 30));
        PeriodeValidite b = new PeriodeValidite(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 12, 31));
        assertThat(a.chevauche(b)).isTrue();
    }

    @Test
    void deuxPeriodesDisjointesNeSeChevauchentPas() {
        PeriodeValidite a = new PeriodeValidite(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31));
        PeriodeValidite b = new PeriodeValidite(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 6, 30));
        assertThat(a.chevauche(b)).isFalse();
    }

    @Test
    void periodeSansFinEstInfinie() {
        PeriodeValidite periode = new PeriodeValidite(LocalDate.of(2026, 1, 1), null);
        assertThat(periode.contient(LocalDate.of(2030, 6, 1))).isTrue();
    }

    @Test
    void debutNulDoitLever() {
        LocalDate fin = LocalDate.of(2026, 1, 1);
        assertThatThrownBy(() -> new PeriodeValidite(null, fin))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("La date de début est obligatoire");
    }

    @Test
    void finEgalementDebutDoitLever() {
        LocalDate debut = LocalDate.of(2026, 6, 1);
        LocalDate fin = LocalDate.of(2026, 6, 1);
        assertThatThrownBy(() -> new PeriodeValidite(debut, fin))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("strictement postérieure");
    }

    @Test
    void finAvantDebutDoitLever() {
        LocalDate debut = LocalDate.of(2026, 6, 1);
        LocalDate fin = LocalDate.of(2026, 1, 1);
        assertThatThrownBy(() -> new PeriodeValidite(debut, fin))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("strictement postérieure");
    }

    @Test
    void chevaucheAvecPeriodeNulleDoitLever() {
        PeriodeValidite periode = new PeriodeValidite(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertThatThrownBy(() -> periode.chevauche(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void contientAvecDateNulleDoitLever() {
        PeriodeValidite periode = new PeriodeValidite(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertThatThrownBy(() -> periode.contient(null))
                .isInstanceOf(NullPointerException.class);
    }
}
