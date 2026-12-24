package ml.kalanblowso.schoolyear.domain.model;

import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SchoolYearTest {

    private static final UUID ETABLISSEMENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    public static final LocalDate DATE_DEBUT = LocalDate.of(2024, 11, 1);
    public static final LocalDate DATE_FIN = LocalDate.of(2025, 1, 31);
    public static final UUID RANDOM_UUID = UUID.randomUUID();
    public static final SchoolPeriod SCHOOL_PERIOD_CHEVAUCHANTE = new SchoolPeriod(
            RANDOM_UUID, "Trimestre 2",
            DATE_DEBUT, DATE_FIN, true
    );

    @Test
    void shouldRejectOverlappingPeriods() {
        // given une annee avec une periode existante 2024-09-01 .. 2024-12-20
        SchoolYear annee = new SchoolYear(
                new SchoolYearId(UUID.randomUUID()), ETABLISSEMENT_ID,
                "2024-2025", LocalDate.of(2024, 9, 1), LocalDate.of(2024, 12, 20),
                true, false, List.of()
        ).ajouterPeriode(new SchoolPeriod(
                UUID.randomUUID(), "Trimestre 1",
                LocalDate.of(2024, 9, 1), LocalDate.of(2024, 12, 20), true
        ));

        // when ajouter une periode chevauchante 2024-11-01 .. 2025-01-31
        // then IllegalArgumentException (chevauchement interdit)
        assertThatThrownBy(() -> annee.ajouterPeriode(SCHOOL_PERIOD_CHEVAUCHANTE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("chevauch");
    }
}
