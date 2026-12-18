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
    void devraitRejeterUneDateEnDebutAvantLaPeriode() {
        PeriodeValidite periode = new PeriodeValidite(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertThat(periode.contient(LocalDate.of(2025, 12, 31))).isFalse();
    }

    @Test
    void devraitRejeterUneDateApresLaFin() {
        PeriodeValidite periode = new PeriodeValidite(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertThat(periode.contient(LocalDate.of(2027, 1, 1))).isFalse();
    }

    @Test
    void finNulleSignifiePasDeBorneSuperieure() {
        PeriodeValidite periode = new PeriodeValidite(LocalDate.of(2026, 1, 1), null);
        assertThat(periode.contient(LocalDate.of(2030, 6, 1))).isTrue();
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
    void debutNulDoitLever() {
        assertThatThrownBy(() -> new PeriodeValidite(null, LocalDate.of(2026, 1, 1)))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void finAvantDebutDoitLever() {
        assertThatThrownBy(() -> new PeriodeValidite(LocalDate.of(2026, 6, 1), LocalDate.of(2026, 1, 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
