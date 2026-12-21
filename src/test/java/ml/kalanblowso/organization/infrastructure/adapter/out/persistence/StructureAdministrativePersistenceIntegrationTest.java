package ml.kalanblowso.organization.infrastructure.adapter.out.persistence;

import ml.kalanblowso.organization.application.port.output.StructureAdministrativeOutputPort;
import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import ml.kalanblowso.organization.domain.model.StructureAdministrative;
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
 * Test d'integration de la couche persistence StructureAdministrative.
 */
@SpringBootTest
@Transactional

class StructureAdministrativePersistenceIntegrationTest {

    @Autowired
    private StructureAdministrativeOutputPort structureAdministrativeOutputPort;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID TYPE_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    @Test
    void savePuisFindByIdDoitRetournerLaMemeStructureAdministrative() {
        StructureAdministrative structure = new StructureAdministrative(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );

        structureAdministrativeOutputPort.save(structure);

        Optional<StructureAdministrative> trouve = structureAdministrativeOutputPort.findById(new Id(ID_1));

        assertThat(trouve).isPresent();
        assertThat(trouve.get().id()).isEqualTo(new Id(ID_1));
        assertThat(trouve.get().code()).isEqualTo("DIR-REG");
        assertThat(trouve.get().nom()).isEqualTo("Direction Regionale");
        assertThat(trouve.get().typeStructureAdministrativeId()).isEqualTo(new Id(TYPE_ID));
        assertThat(trouve.get().statut()).isEqualTo(StatutStructureAdministrative.ACTIVE);
    }

    @Test
    void savePuisFindByCodeDoitRetournerLaStructureAdministrative() {
        StructureAdministrative structure = new StructureAdministrative(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );

        structureAdministrativeOutputPort.save(structure);

        Optional<StructureAdministrative> trouve = structureAdministrativeOutputPort.findByCode("DIR-REG");

        assertThat(trouve).isPresent();
        assertThat(trouve.get().code()).isEqualTo("DIR-REG");
        assertThat(trouve.get().nom()).isEqualTo("Direction Regionale");
    }

    @Test
    void findByCodeInexistantDoitRetournerVide() {
        Optional<StructureAdministrative> trouve = structureAdministrativeOutputPort.findByCode("INEXISTANT");

        assertThat(trouve).isEmpty();
    }

    @Test
    void existsByIdDoitRetournerVraiApresSave() {
        StructureAdministrative structure = new StructureAdministrative(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );

        structureAdministrativeOutputPort.save(structure);

        assertThat(structureAdministrativeOutputPort.existsById(new Id(ID_1))).isTrue();
        assertThat(structureAdministrativeOutputPort.existsById(new Id(UUID.randomUUID()))).isFalse();
    }

    @Test
    void deleteDoitSupprimerLaStructureAdministrative() {
        StructureAdministrative structure = new StructureAdministrative(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );

        structureAdministrativeOutputPort.save(structure);
        structureAdministrativeOutputPort.delete(structure);

        assertThat(structureAdministrativeOutputPort.findById(new Id(ID_1))).isEmpty();
        assertThat(structureAdministrativeOutputPort.existsById(new Id(ID_1))).isFalse();
    }

    @Test
    void findAllDoitRetournerToutesLesStructuresAdministratives() {
        StructureAdministrative s1 = new StructureAdministrative(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );
        StructureAdministrative s2 = new StructureAdministrative(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "INSP", "Inspection",
                new Id(TYPE_ID), StatutStructureAdministrative.INACTIVE
        );

        structureAdministrativeOutputPort.save(s1);
        structureAdministrativeOutputPort.save(s2);

        PageResult<StructureAdministrative> toutes = structureAdministrativeOutputPort.findAll(PageRequest.of(0, 20));

        assertThat(toutes.getContent()).hasSize(2);
        assertThat(toutes.getContent()).extracting(StructureAdministrative::code).containsExactlyInAnyOrder("DIR-REG", "INSP");
    }

    @Test
    void findByStatutDoitFiltrerParStatut() {
        StructureAdministrative active = new StructureAdministrative(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );
        StructureAdministrative inactive = new StructureAdministrative(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "INSP", "Inspection",
                new Id(TYPE_ID), StatutStructureAdministrative.INACTIVE
        );

        structureAdministrativeOutputPort.save(active);
        structureAdministrativeOutputPort.save(inactive);

        List<StructureAdministrative> actives = structureAdministrativeOutputPort.findByStatut(StatutStructureAdministrative.ACTIVE);

        assertThat(actives).hasSize(1);
        assertThat(actives.get(0).code()).isEqualTo("DIR-REG");
    }
}
