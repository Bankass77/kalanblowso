package ml.kalanblowso.organization.infrastructure.adapter.out.persistence;

import ml.kalanblowso.organization.application.port.output.CompatibiliteTypeGeographiqueOutputPort;
import ml.kalanblowso.organization.domain.model.CompatibiliteTypeGeographique;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test d'integration de la couche persistence CompatibiliteTypeGeographique.
 */
@SpringBootTest
@Transactional

class CompatibiliteTypeGeographiquePersistenceIntegrationTest {

    @Autowired
    private CompatibiliteTypeGeographiqueOutputPort compatibiliteTypeGeographiqueOutputPort;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID ID_2 = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID ID_3 = UUID.fromString("33333333-3333-3333-3333-333333333333");
    private static final UUID PARENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID ENFANT_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    private static final UUID AUTRE_ENFANT_ID = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");

    @Test
    void savePuisFindByIdDoitRetournerLaMemeCompatibilite() {
        CompatibiliteTypeGeographique compatibilite = new CompatibiliteTypeGeographique(
                new Id(ID_1), new Id(PARENT_ID), new Id(ENFANT_ID),
                StatutReference.ACTIVE
        );

        compatibiliteTypeGeographiqueOutputPort.save(compatibilite);

        Optional<CompatibiliteTypeGeographique> trouve = compatibiliteTypeGeographiqueOutputPort.findById(new Id(ID_1));

        assertThat(trouve).isPresent();
        assertThat(trouve.get().id()).isEqualTo(new Id(ID_1));
        assertThat(trouve.get().typeParentId()).isEqualTo(new Id(PARENT_ID));
        assertThat(trouve.get().typeEnfantId()).isEqualTo(new Id(ENFANT_ID));
        assertThat(trouve.get().statut()).isEqualTo(StatutReference.ACTIVE);
    }

    @Test
    void findByTypeParentIdDoitFiltrerParParent() {
        CompatibiliteTypeGeographique c1 = new CompatibiliteTypeGeographique(
                new Id(ID_1), new Id(PARENT_ID), new Id(ENFANT_ID),
                StatutReference.ACTIVE
        );
        CompatibiliteTypeGeographique c2 = new CompatibiliteTypeGeographique(
                new Id(ID_2), new Id(PARENT_ID), new Id(AUTRE_ENFANT_ID),
                StatutReference.ACTIVE
        );
        CompatibiliteTypeGeographique c3 = new CompatibiliteTypeGeographique(
                new Id(ID_3), new Id(UUID.randomUUID()), new Id(ENFANT_ID),
                StatutReference.ACTIVE
        );

        compatibiliteTypeGeographiqueOutputPort.save(c1);
        compatibiliteTypeGeographiqueOutputPort.save(c2);
        compatibiliteTypeGeographiqueOutputPort.save(c3);

        List<CompatibiliteTypeGeographique> parParent = compatibiliteTypeGeographiqueOutputPort.findByTypeParentId(new Id(PARENT_ID));

        assertThat(parParent).hasSize(2);
        assertThat(parParent).extracting(CompatibiliteTypeGeographique::typeEnfantId)
                .containsExactlyInAnyOrder(new Id(ENFANT_ID), new Id(AUTRE_ENFANT_ID));
    }

    @Test
    void findByTypeEnfantIdDoitFiltrerParEnfant() {
        CompatibiliteTypeGeographique c1 = new CompatibiliteTypeGeographique(
                new Id(ID_1), new Id(PARENT_ID), new Id(ENFANT_ID),
                StatutReference.ACTIVE
        );
        CompatibiliteTypeGeographique c2 = new CompatibiliteTypeGeographique(
                new Id(ID_2), new Id(AUTRE_ENFANT_ID), new Id(ENFANT_ID),
                StatutReference.ACTIVE
        );

        compatibiliteTypeGeographiqueOutputPort.save(c1);
        compatibiliteTypeGeographiqueOutputPort.save(c2);

        List<CompatibiliteTypeGeographique> parEnfant = compatibiliteTypeGeographiqueOutputPort.findByTypeEnfantId(new Id(ENFANT_ID));

        assertThat(parEnfant).hasSize(2);
    }

    @Test
    void findByStatutDoitFiltrerParStatut() {
        CompatibiliteTypeGeographique active = new CompatibiliteTypeGeographique(
                new Id(ID_1), new Id(PARENT_ID), new Id(ENFANT_ID),
                StatutReference.ACTIVE
        );
        CompatibiliteTypeGeographique inactive = new CompatibiliteTypeGeographique(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                new Id(PARENT_ID), new Id(UUID.randomUUID()),
                StatutReference.INACTIVE
        );

        compatibiliteTypeGeographiqueOutputPort.save(active);
        compatibiliteTypeGeographiqueOutputPort.save(inactive);

        List<CompatibiliteTypeGeographique> actives = compatibiliteTypeGeographiqueOutputPort.findByStatut(StatutReference.ACTIVE);

        assertThat(actives).hasSize(1);
        assertThat(actives.get(0).typeParentId()).isEqualTo(new Id(PARENT_ID));
        assertThat(actives.get(0).typeEnfantId()).isEqualTo(new Id(ENFANT_ID));
    }

    @Test
    void existsByIdDoitRetournerVraiApresSave() {
        CompatibiliteTypeGeographique compatibilite = new CompatibiliteTypeGeographique(
                new Id(ID_1), new Id(PARENT_ID), new Id(ENFANT_ID),
                StatutReference.ACTIVE
        );

        compatibiliteTypeGeographiqueOutputPort.save(compatibilite);

        assertThat(compatibiliteTypeGeographiqueOutputPort.existsById(new Id(ID_1))).isTrue();
        assertThat(compatibiliteTypeGeographiqueOutputPort.existsById(new Id(UUID.randomUUID()))).isFalse();
    }

    @Test
    void deleteDoitSupprimerLaCompatibilite() {
        CompatibiliteTypeGeographique compatibilite = new CompatibiliteTypeGeographique(
                new Id(ID_1), new Id(PARENT_ID), new Id(ENFANT_ID),
                StatutReference.ACTIVE
        );

        compatibiliteTypeGeographiqueOutputPort.save(compatibilite);
        compatibiliteTypeGeographiqueOutputPort.delete(compatibilite);

        assertThat(compatibiliteTypeGeographiqueOutputPort.findById(new Id(ID_1))).isEmpty();
        assertThat(compatibiliteTypeGeographiqueOutputPort.existsById(new Id(ID_1))).isFalse();
    }
}
