package ml.kalanblowso.schoolyear.infrastructure.adapter.out.persistence;

import ml.kalanblowso.schoolyear.application.port.output.SchoolYearRepository;
import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test d'integration de la persistence SchoolYear (vrai adaptateur JPA contre H2).
 */
@SpringBootTest
@Transactional
class SchoolYearPersistenceIntegrationTest {

    @Autowired
    private SchoolYearRepository repository;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID ETABLISSEMENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    @Test
    void savePuisFindByIdDoitRetournerLaMemeAnnee() {
        SchoolYear annee = new SchoolYear(
                new SchoolYearId(ID_1), ETABLISSEMENT_ID, "2024-2025",
                LocalDate.of(2024, 9, 1), LocalDate.of(2024, 12, 20), true, false, List.of()
        );

        repository.save(annee);

        Optional<SchoolYear> retrouve = repository.findById(new SchoolYearId(ID_1));

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().id()).isEqualTo(new SchoolYearId(ID_1));
        assertThat(retrouve.get().libelle()).isEqualTo("2024-2025");
        assertThat(retrouve.get().cloturee()).isFalse();
        assertThat(retrouve.get().periods()).isEmpty();
    }
}
