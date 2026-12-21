package ml.kalanblowso.organization.infrastructure.adapter.out.persistence;

import ml.kalanblowso.organization.application.port.output.StatutJuridiqueOutputPort;
import ml.kalanblowso.organization.domain.model.StatutJuridique;
import ml.kalanblowso.organization.domain.model.StatutReference;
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
 * Test d'integration de la couche persistence StatutJuridique.
 */
@SpringBootTest
@Transactional

class StatutJuridiquePersistenceIntegrationTest {

    @Autowired
    private StatutJuridiqueOutputPort statutJuridiqueOutputPort;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void savePuisFindByIdDoitRetournerLeMemeStatutJuridique() {
        StatutJuridique statut = new StatutJuridique(
                new Id(ID_1), "PUB", "Public", "Etablissement public",
                StatutReference.ACTIVE
        );

        statutJuridiqueOutputPort.save(statut);

        Optional<StatutJuridique> trouve = statutJuridiqueOutputPort.findById(new Id(ID_1));

        assertThat(trouve).isPresent();
        assertThat(trouve.get().id()).isEqualTo(new Id(ID_1));
        assertThat(trouve.get().code()).isEqualTo("PUB");
        assertThat(trouve.get().libelle()).isEqualTo("Public");
        assertThat(trouve.get().description()).isEqualTo("Etablissement public");
        assertThat(trouve.get().statut()).isEqualTo(StatutReference.ACTIVE);
    }

    @Test
    void savePuisFindByCodeDoitRetournerLeStatutJuridique() {
        StatutJuridique statut = new StatutJuridique(
                new Id(ID_1), "PUB", "Public", "Etablissement public",
                StatutReference.ACTIVE
        );

        statutJuridiqueOutputPort.save(statut);

        Optional<StatutJuridique> trouve = statutJuridiqueOutputPort.findByCode("PUB");

        assertThat(trouve).isPresent();
        assertThat(trouve.get().code()).isEqualTo("PUB");
        assertThat(trouve.get().libelle()).isEqualTo("Public");
    }

    @Test
    void findByCodeInexistantDoitRetournerVide() {
        Optional<StatutJuridique> trouve = statutJuridiqueOutputPort.findByCode("INEXISTANT");

        assertThat(trouve).isEmpty();
    }

    @Test
    void existsByIdDoitRetournerVraiApresSave() {
        StatutJuridique statut = new StatutJuridique(
                new Id(ID_1), "PUB", "Public", "Etablissement public",
                StatutReference.ACTIVE
        );

        statutJuridiqueOutputPort.save(statut);

        assertThat(statutJuridiqueOutputPort.existsById(new Id(ID_1))).isTrue();
        assertThat(statutJuridiqueOutputPort.existsById(new Id(UUID.randomUUID()))).isFalse();
    }

    @Test
    void deleteDoitSupprimerLeStatutJuridique() {
        StatutJuridique statut = new StatutJuridique(
                new Id(ID_1), "PUB", "Public", "Etablissement public",
                StatutReference.ACTIVE
        );

        statutJuridiqueOutputPort.save(statut);
        statutJuridiqueOutputPort.delete(statut);

        assertThat(statutJuridiqueOutputPort.findById(new Id(ID_1))).isEmpty();
        assertThat(statutJuridiqueOutputPort.existsById(new Id(ID_1))).isFalse();
    }

    @Test
    void findAllDoitRetournerTousLesStatutsJuridiques() {
        StatutJuridique s1 = new StatutJuridique(
                new Id(ID_1), "PUB", "Public", "Etablissement public",
                StatutReference.ACTIVE
        );
        StatutJuridique s2 = new StatutJuridique(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "PRIV", "Prive", "Etablissement prive",
                StatutReference.INACTIVE
        );

        statutJuridiqueOutputPort.save(s1);
        statutJuridiqueOutputPort.save(s2);

        PageResult<StatutJuridique> tous = statutJuridiqueOutputPort.findAll(PageRequest.of(0, 20));

        assertThat(tous.getContent()).hasSize(2);
        assertThat(tous.getContent()).extracting(StatutJuridique::code).containsExactlyInAnyOrder("PUB", "PRIV");
    }

    @Test
    void findByStatutDoitFiltrerParStatut() {
        StatutJuridique active = new StatutJuridique(
                new Id(ID_1), "PUB", "Public", "Etablissement public",
                StatutReference.ACTIVE
        );
        StatutJuridique inactive = new StatutJuridique(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "PRIV", "Prive", "Etablissement prive",
                StatutReference.INACTIVE
        );

        statutJuridiqueOutputPort.save(active);
        statutJuridiqueOutputPort.save(inactive);

        List<StatutJuridique> actives = statutJuridiqueOutputPort.findByStatut(StatutReference.ACTIVE);

        assertThat(actives).hasSize(1);
        assertThat(actives.get(0).code()).isEqualTo("PUB");
    }
}
