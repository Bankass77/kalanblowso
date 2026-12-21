package ml.kalanblowso.organization.infrastructure.adapter.out.persistence;

import ml.kalanblowso.organization.application.port.output.TypeStructureAdministrativeOutputPort;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.model.TypeStructureAdministrative;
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
 * Test d'integration de la couche persistence TypeStructureAdministrative.
 */
@SpringBootTest
@Transactional

class TypeStructureAdministrativePersistenceIntegrationTest {

    @Autowired
    private TypeStructureAdministrativeOutputPort typeStructureAdministrativeOutputPort;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void savePuisFindByIdDoitRetournerLeMemeTypeStructureAdministrative() {
        TypeStructureAdministrative type = new TypeStructureAdministrative(
                new Id(ID_1), "MIN", "Ministere", "Ministere de l'Education",
                StatutReference.ACTIVE
        );

        typeStructureAdministrativeOutputPort.save(type);

        Optional<TypeStructureAdministrative> trouve = typeStructureAdministrativeOutputPort.findById(new Id(ID_1));

        assertThat(trouve).isPresent();
        assertThat(trouve.get().id()).isEqualTo(new Id(ID_1));
        assertThat(trouve.get().code()).isEqualTo("MIN");
        assertThat(trouve.get().libelle()).isEqualTo("Ministere");
        assertThat(trouve.get().description()).isEqualTo("Ministere de l'Education");
        assertThat(trouve.get().statut()).isEqualTo(StatutReference.ACTIVE);
    }

    @Test
    void savePuisFindByCodeDoitRetournerLeTypeStructureAdministrative() {
        TypeStructureAdministrative type = new TypeStructureAdministrative(
                new Id(ID_1), "MIN", "Ministere", "Ministere de l'Education",
                StatutReference.ACTIVE
        );

        typeStructureAdministrativeOutputPort.save(type);

        Optional<TypeStructureAdministrative> trouve = typeStructureAdministrativeOutputPort.findByCode("MIN");

        assertThat(trouve).isPresent();
        assertThat(trouve.get().code()).isEqualTo("MIN");
        assertThat(trouve.get().libelle()).isEqualTo("Ministere");
    }

    @Test
    void findByCodeInexistantDoitRetournerVide() {
        Optional<TypeStructureAdministrative> trouve = typeStructureAdministrativeOutputPort.findByCode("INEXISTANT");

        assertThat(trouve).isEmpty();
    }

    @Test
    void existsByIdDoitRetournerVraiApresSave() {
        TypeStructureAdministrative type = new TypeStructureAdministrative(
                new Id(ID_1), "MIN", "Ministere", "Ministere de l'Education",
                StatutReference.ACTIVE
        );

        typeStructureAdministrativeOutputPort.save(type);

        assertThat(typeStructureAdministrativeOutputPort.existsById(new Id(ID_1))).isTrue();
        assertThat(typeStructureAdministrativeOutputPort.existsById(new Id(UUID.randomUUID()))).isFalse();
    }

    @Test
    void deleteDoitSupprimerLeTypeStructureAdministrative() {
        TypeStructureAdministrative type = new TypeStructureAdministrative(
                new Id(ID_1), "MIN", "Ministere", "Ministere de l'Education",
                StatutReference.ACTIVE
        );

        typeStructureAdministrativeOutputPort.save(type);
        typeStructureAdministrativeOutputPort.delete(type);

        assertThat(typeStructureAdministrativeOutputPort.findById(new Id(ID_1))).isEmpty();
        assertThat(typeStructureAdministrativeOutputPort.existsById(new Id(ID_1))).isFalse();
    }

    @Test
    void findAllDoitRetournerTousLesTypesStructureAdministrative() {
        TypeStructureAdministrative t1 = new TypeStructureAdministrative(
                new Id(ID_1), "MIN", "Ministere", "Ministere de l'Education",
                StatutReference.ACTIVE
        );
        TypeStructureAdministrative t2 = new TypeStructureAdministrative(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "RECT", "Rectorat", "Rectorat academique",
                StatutReference.INACTIVE
        );

        typeStructureAdministrativeOutputPort.save(t1);
        typeStructureAdministrativeOutputPort.save(t2);

        PageResult<TypeStructureAdministrative> tous = typeStructureAdministrativeOutputPort.findAll(PageRequest.of(0, 20));

        assertThat(tous.getContent()).hasSize(2);
        assertThat(tous.getContent()).extracting(TypeStructureAdministrative::code).containsExactlyInAnyOrder("MIN", "RECT");
    }

    @Test
    void findByStatutDoitFiltrerParStatut() {
        TypeStructureAdministrative active = new TypeStructureAdministrative(
                new Id(ID_1), "MIN", "Ministere", "Ministere de l'Education",
                StatutReference.ACTIVE
        );
        TypeStructureAdministrative inactive = new TypeStructureAdministrative(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "RECT", "Rectorat", "Rectorat academique",
                StatutReference.INACTIVE
        );

        typeStructureAdministrativeOutputPort.save(active);
        typeStructureAdministrativeOutputPort.save(inactive);

        List<TypeStructureAdministrative> actives = typeStructureAdministrativeOutputPort.findByStatut(StatutReference.ACTIVE);

        assertThat(actives).hasSize(1);
        assertThat(actives.get(0).code()).isEqualTo("MIN");
    }
}
