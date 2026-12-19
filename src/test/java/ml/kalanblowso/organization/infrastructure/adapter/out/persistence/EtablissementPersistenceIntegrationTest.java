package ml.kalanblowso.organization.infrastructure.adapter.out.persistence;

import ml.kalanblowso.organization.application.port.output.EtablissementOutputPort;
import ml.kalanblowso.organization.domain.model.Etablissement;
import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.EtablissementOutputAdapter;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.EtablissementMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.EtablissementJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test d'integration de la couche persistence Etablissement.
 * Teste le vrai adaptateur (JPA + mapper + output adapter) contre une base H2 en memoire.
 */
@SpringBootTest
@Transactional

class EtablissementPersistenceIntegrationTest {

    @Autowired
    private EtablissementOutputPort etablissementOutputPort;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID TYPE_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID STATUT_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

    @Test
    void savePuisFindByIdDoitRetournerLeMemeEtablissement() {
        Etablissement etablissement = new Etablissement(
                new Id(ID_1),
                "ETB-001",
                "Ecole Jules Ferry",
                "Jules Ferry",
                "15 rue de la Paix, Paris",
                48.8566,
                2.3522,
                new Id(TYPE_ID),
                new Id(STATUT_ID),
                StatutEtablissement.ACTIF
        );

        etablissementOutputPort.save(etablissement);

        Optional<Etablissement> retrouve = etablissementOutputPort.findById(new Id(ID_1));

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().id()).isEqualTo(new Id(ID_1));
        assertThat(retrouve.get().code()).isEqualTo("ETB-001");
        assertThat(retrouve.get().nomOfficiel()).isEqualTo("Ecole Jules Ferry");
        assertThat(retrouve.get().nomUsuel()).isEqualTo("Jules Ferry");
        assertThat(retrouve.get().adresse()).isEqualTo("15 rue de la Paix, Paris");
        assertThat(retrouve.get().latitude()).isEqualTo(48.8566);
        assertThat(retrouve.get().longitude()).isEqualTo(2.3522);
        assertThat(retrouve.get().typeEtablissementId()).isEqualTo(new Id(TYPE_ID));
        assertThat(retrouve.get().statutJuridiqueId()).isEqualTo(new Id(STATUT_ID));
        assertThat(retrouve.get().statut()).isEqualTo(StatutEtablissement.ACTIF);
    }

    @Test
    void savePuisFindByCodeDoitRetournerLEtablissement() {
        Etablissement etablissement = new Etablissement(
                new Id(ID_1), "ETB-001", "Ecole Jules Ferry", "Jules Ferry",
                "15 rue de la Paix, Paris", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );

        etablissementOutputPort.save(etablissement);

        Optional<Etablissement> retrouve = etablissementOutputPort.findByCode("ETB-001");

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().code()).isEqualTo("ETB-001");
        assertThat(retrouve.get().nomOfficiel()).isEqualTo("Ecole Jules Ferry");
    }

    @Test
    void findByCodeInexistantDoitRetournerVide() {
        Optional<Etablissement> trouve = etablissementOutputPort.findByCode("INEXISTANT");

        assertThat(trouve).isEmpty();
    }

    @Test
    void existsByIdDoitRetournerVraiApresSave() {
        Etablissement etablissement = new Etablissement(
                new Id(ID_1), "ETB-001", "Ecole Jules Ferry", "Jules Ferry",
                "15 rue de la Paix, Paris", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );

        etablissementOutputPort.save(etablissement);

        assertThat(etablissementOutputPort.existsById(new Id(ID_1))).isTrue();
        assertThat(etablissementOutputPort.existsById(new Id(UUID.randomUUID()))).isFalse();
    }

    @Test
    void deleteDoitSupprimerLEtablissement() {
        Etablissement etablissement = new Etablissement(
                new Id(ID_1), "ETB-001", "Ecole Jules Ferry", "Jules Ferry",
                "15 rue de la Paix, Paris", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );

        etablissementOutputPort.save(etablissement);
        etablissementOutputPort.delete(etablissement);

        assertThat(etablissementOutputPort.findById(new Id(ID_1))).isEmpty();
        assertThat(etablissementOutputPort.existsById(new Id(ID_1))).isFalse();
    }

    @Test
    void findAllDoitRetournerTousLesEtablissements() {
        Etablissement e1 = new Etablissement(
                new Id(ID_1), "ETB-001", "Ecole A", "A", "Adresse A", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );
        Etablissement e2 = new Etablissement(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "ETB-002", "Ecole B", "B", "Adresse B", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.SUSPENDU
        );

        etablissementOutputPort.save(e1);
        etablissementOutputPort.save(e2);

        List<Etablissement> tous = etablissementOutputPort.findAll();

        assertThat(tous).hasSize(2);
        assertThat(tous).extracting(Etablissement::code).containsExactlyInAnyOrder("ETB-001", "ETB-002");
    }

    @Test
    void findByStatutDoitFiltrerParStatut() {
        Etablissement actif = new Etablissement(
                new Id(ID_1), "ETB-001", "Ecole A", "A", "Adresse A", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );
        Etablissement ferme = new Etablissement(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "ETB-002", "Ecole B", "B", "Adresse B", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.FERME
        );

        etablissementOutputPort.save(actif);
        etablissementOutputPort.save(ferme);

        List<Etablissement> actifs = etablissementOutputPort.findByStatut(StatutEtablissement.ACTIF);

        assertThat(actifs).hasSize(1);
        assertThat(actifs.get(0).code()).isEqualTo("ETB-001");
    }
}
