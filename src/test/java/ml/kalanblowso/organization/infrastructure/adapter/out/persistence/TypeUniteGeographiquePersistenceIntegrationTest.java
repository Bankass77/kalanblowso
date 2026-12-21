package ml.kalanblowso.organization.infrastructure.adapter.out.persistence;

import ml.kalanblowso.organization.application.port.output.TypeUniteGeographiqueOutputPort;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.model.TypeUniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;



import java.util.List;
import java.util.Optional;
import java.util.UUID;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test d'integration de la couche persistence TypeUniteGeographique.
 */
@SpringBootTest
@Transactional

class TypeUniteGeographiquePersistenceIntegrationTest {

    @Autowired
    private TypeUniteGeographiqueOutputPort typeUniteGeographiqueOutputPort;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void savePuisFindByIdDoitRetournerLeMemeTypeUniteGeographique() {
        TypeUniteGeographique type = new TypeUniteGeographique(
                new Id(ID_1), "PAYS", "Pays", "Niveau pays",
                StatutReference.ACTIVE
        );

        typeUniteGeographiqueOutputPort.save(type);

        Optional<TypeUniteGeographique> trouve = typeUniteGeographiqueOutputPort.findById(new Id(ID_1));

        assertThat(trouve).isPresent();
        assertThat(trouve.get().id()).isEqualTo(new Id(ID_1));
        assertThat(trouve.get().code()).isEqualTo("PAYS");
        assertThat(trouve.get().libelle()).isEqualTo("Pays");
        assertThat(trouve.get().description()).isEqualTo("Niveau pays");
        assertThat(trouve.get().statut()).isEqualTo(StatutReference.ACTIVE);
    }

    @Test
    void savePuisFindByCodeDoitRetournerLeTypeUniteGeographique() {
        TypeUniteGeographique type = new TypeUniteGeographique(
                new Id(ID_1), "PAYS", "Pays", "Niveau pays",
                StatutReference.ACTIVE
        );

        typeUniteGeographiqueOutputPort.save(type);

        Optional<TypeUniteGeographique> trouve = typeUniteGeographiqueOutputPort.findByCode("PAYS");

        assertThat(trouve).isPresent();
        assertThat(trouve.get().code()).isEqualTo("PAYS");
        assertThat(trouve.get().libelle()).isEqualTo("Pays");
    }

    @Test
    void findByCodeInexistantDoitRetournerVide() {
        Optional<TypeUniteGeographique> trouve = typeUniteGeographiqueOutputPort.findByCode("INEXISTANT");

        assertThat(trouve).isEmpty();
    }

    @Test
    void existsByIdDoitRetournerVraiApresSave() {
        TypeUniteGeographique type = new TypeUniteGeographique(
                new Id(ID_1), "PAYS", "Pays", "Niveau pays",
                StatutReference.ACTIVE
        );

        typeUniteGeographiqueOutputPort.save(type);

        assertThat(typeUniteGeographiqueOutputPort.existsById(new Id(ID_1))).isTrue();
        assertThat(typeUniteGeographiqueOutputPort.existsById(new Id(UUID.randomUUID()))).isFalse();
    }

    @Test
    void deleteDoitSupprimerLeTypeUniteGeographique() {
        TypeUniteGeographique type = new TypeUniteGeographique(
                new Id(ID_1), "PAYS", "Pays", "Niveau pays",
                StatutReference.ACTIVE
        );

        typeUniteGeographiqueOutputPort.save(type);
        typeUniteGeographiqueOutputPort.delete(type);

        assertThat(typeUniteGeographiqueOutputPort.findById(new Id(ID_1))).isEmpty();
        assertThat(typeUniteGeographiqueOutputPort.existsById(new Id(ID_1))).isFalse();
    }

    @Test
    void findAllDoitRetournerTousLesTypesUniteGeographique() {
        TypeUniteGeographique t1 = new TypeUniteGeographique(
                new Id(ID_1), "PAYS", "Pays", "Niveau pays",
                StatutReference.ACTIVE
        );
        TypeUniteGeographique t2 = new TypeUniteGeographique(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "COMM", "Commune", "Niveau commune",
                StatutReference.INACTIVE
        );

        typeUniteGeographiqueOutputPort.save(t1);
        typeUniteGeographiqueOutputPort.save(t2);

        PageResult<TypeUniteGeographique> tous = typeUniteGeographiqueOutputPort.findAll(PageRequest.of(0, 20));

        assertThat(tous.getContent()).hasSize(2);
        assertThat(tous.getContent()).extracting(TypeUniteGeographique::code).containsExactlyInAnyOrder("PAYS", "COMM");
    }

    @Test
    void findByStatutDoitFiltrerParStatut() {
        TypeUniteGeographique active = new TypeUniteGeographique(
                new Id(ID_1), "PAYS", "Pays", "Niveau pays",
                StatutReference.ACTIVE
        );
        TypeUniteGeographique inactive = new TypeUniteGeographique(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "COMM", "Commune", "Niveau commune",
                StatutReference.INACTIVE
        );

        typeUniteGeographiqueOutputPort.save(active);
        typeUniteGeographiqueOutputPort.save(inactive);

        List<TypeUniteGeographique> actives = typeUniteGeographiqueOutputPort.findByStatut(StatutReference.ACTIVE);

        assertThat(actives).hasSize(1);
        assertThat(actives.get(0).code()).isEqualTo("PAYS");
    }
}
