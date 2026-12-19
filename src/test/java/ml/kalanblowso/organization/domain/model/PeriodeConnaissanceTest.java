package ml.kalanblowso.organization.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PeriodeConnaissanceTest {

    private static final Instant DEBUT = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant FIN = Instant.parse("2026-12-31T23:59:59Z");

    @Test
    void devraitContenirUnInstantDansLaPeriode() {
        PeriodeConnaissance periode = new PeriodeConnaissance(DEBUT, FIN);
        assertThat(periode.contient(Instant.parse("2026-06-15T12:00:00Z"))).isTrue();
    }

    @Test
    void devraitContenirLInstantDebut() {
        PeriodeConnaissance periode = new PeriodeConnaissance(DEBUT, FIN);
        assertThat(periode.contient(DEBUT)).isTrue();
    }

    @Test
    void neDevraitPasContenirLInstantFinBorneOuverte() {
        PeriodeConnaissance periode = new PeriodeConnaissance(DEBUT, FIN);
        assertThat(periode.contient(FIN)).isFalse();
    }

    @Test
    void periodeSansFinEstInfinie() {
        PeriodeConnaissance periode = new PeriodeConnaissance(DEBUT, null);
        assertThat(periode.contient(Instant.parse("2030-06-01T00:00:00Z"))).isTrue();
    }

    @Test
    void debutNulDoitLever() {
        assertThatThrownBy(() -> new PeriodeConnaissance(null, FIN))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("L'instant de début est obligatoire");
    }

    @Test
    void finEgalementDebutDoitLever() {
        assertThatThrownBy(() -> new PeriodeConnaissance(DEBUT, DEBUT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("strictement postérieure");
    }

    @Test
    void finAvantDebutDoitLever() {
        assertThatThrownBy(() -> new PeriodeConnaissance(FIN, DEBUT))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("strictement postérieure");
    }

    @Test
    void contientAvecInstantNulDoitLever() {
        PeriodeConnaissance periode = new PeriodeConnaissance(DEBUT, FIN);
        assertThatThrownBy(() -> periode.contient(null))
                .isInstanceOf(NullPointerException.class);
    }
}
