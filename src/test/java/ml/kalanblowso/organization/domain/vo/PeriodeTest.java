package ml.kalanblowso.organization.domain.vo;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PeriodeTest {

    @Test
    void shouldCreatePeriodeWithValidDates() {
        Periode periode = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));

        assertThat(periode.getDateDebut()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(periode.getDateFin()).isEqualTo(LocalDate.of(2027, 6, 30));
    }

    @Test
    void shouldRejectNullDateDebut() {
        LocalDate dateFin = LocalDate.of(2027, 6, 30);
        assertThatThrownBy(() -> Periode.of(null, dateFin))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("La date de début est obligatoire");
    }

    @Test
    void shouldRejectNullDateFin() {
        LocalDate dateDebut = LocalDate.of(2026, 9, 1);
        assertThatThrownBy(() -> Periode.of(dateDebut, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("La date de fin est obligatoire");
    }

    @Test
    void shouldRejectDateFinBeforeDateDebut() {
        LocalDate dateFin = LocalDate.of(2027, 6, 30);
        LocalDate dateDebut = LocalDate.of(2026, 9, 1);
        assertThatThrownBy(() -> Periode.of(dateFin, dateDebut))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("La date de fin doit être postérieure ou égale à la date de début");
    }

    @Test
    void shouldAcceptSameDateForDebutAndFin() {
        Periode periode = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 1));

        assertThat(periode.dureeEnJours()).isEqualTo(1);
    }

    @Test
    void contientShouldReturnTrueForDateInside() {
        Periode periode = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));

        assertThat(periode.contient(LocalDate.of(2027, 1, 15))).isTrue();
    }

    @Test
    void contientShouldReturnTrueForBoundaryDates() {
        Periode periode = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));

        assertThat(periode.contient(LocalDate.of(2026, 9, 1))).isTrue();
        assertThat(periode.contient(LocalDate.of(2027, 6, 30))).isTrue();
    }

    @Test
    void contientShouldReturnFalseForDateOutside() {
        Periode periode = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));

        assertThat(periode.contient(LocalDate.of(2026, 8, 31))).isFalse();
        assertThat(periode.contient(LocalDate.of(2027, 7, 1))).isFalse();
    }

    @Test
    void contientShouldRejectNullDate() {
        Periode periode = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));

        assertThatThrownBy(() -> periode.contient(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void chevaucheShouldReturnTrueForOverlappingPeriodes() {
        Periode a = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 1, 31));
        Periode b = Periode.of(LocalDate.of(2027, 1, 15), LocalDate.of(2027, 6, 30));

        assertThat(a.chevauche(b)).isTrue();
    }

    @Test
    void chevaucheShouldReturnFalseForDisjointPeriodes() {
        Periode a = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 31));
        Periode b = Periode.of(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 6, 30));

        assertThat(a.chevauche(b)).isFalse();
    }

    @Test
    void chevaucheShouldReturnTrueForSamePeriodes() {
        Periode a = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));
        Periode b = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));

        assertThat(a.chevauche(b)).isTrue();
    }

    @Test
    void chevaucheShouldRejectNullAutre() {
        Periode a = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));

        assertThatThrownBy(() -> a.chevauche(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void dureeEnJoursShouldCountInclusiveDays() {
        Periode periode = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 3));

        assertThat(periode.dureeEnJours()).isEqualTo(3);
    }

    @Test
    void shouldBeEqualForSameDates() {
        Periode a = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));
        Periode b = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));

        assertThat(a).isEqualTo(b);
    }

    @Test
    void shouldNotBeEqualForDifferentDates() {
        Periode a = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));
        Periode b = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 29));

        assertThat(a).isNotEqualTo(b);
    }

    @Test
    void toStringShouldShowDebutAndFin() {
        Periode periode = Periode.of(LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));

        assertThat(periode.toString()).hasToString("2026-09-01 - 2027-06-30");
    }
}
