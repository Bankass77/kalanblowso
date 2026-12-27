package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence;

import ml.kalanblowso.academicstructure.application.port.output.SchoolClassRepository;
import ml.kalanblowso.academicstructure.domain.model.SchoolClass;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test d'integration de la persistence SchoolClass (vrai adaptateur JPA + mapper contre H2).
 */
@SpringBootTest
@Transactional
class SchoolClassPersistenceIntegrationTest {

    @Autowired
    private SchoolClassRepository repository;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID ETABLISSEMENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    @Test
    void savePuisFindByIdDoitRetournerLaMemeClasseAvecAnnee() {
        SchoolClass classe = new SchoolClass(
                new SchoolClassId(ID_1), ETABLISSEMENT_ID, "6A", 6, true, UUID.fromString("11111111-1111-1111-1111-111111111002"), 30, null
        );

        repository.save(classe);

        Optional<SchoolClass> retrouve = repository.findById(new SchoolClassId(ID_1));

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().id()).isEqualTo(new SchoolClassId(ID_1));
        assertThat(retrouve.get().codeClasse()).isEqualTo("6A");
        assertThat(retrouve.get().niveauOrdre()).isEqualTo(6);
        assertThat(retrouve.get().actif()).isTrue();
        assertThat(retrouve.get().etablissementId()).isEqualTo(ETABLISSEMENT_ID);
        assertThat(retrouve.get().schoolYearId()).isEqualTo(UUID.fromString("11111111-1111-1111-1111-111111111002"));
    }
}
