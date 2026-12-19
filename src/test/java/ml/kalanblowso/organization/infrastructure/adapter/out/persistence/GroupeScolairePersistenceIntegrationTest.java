package ml.kalanblowso.organization.infrastructure.adapter.out.persistence;

import ml.kalanblowso.organization.application.port.output.GroupeScolaireOutputPort;
import ml.kalanblowso.organization.domain.model.GroupeScolaire;
import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.GroupeScolaireOutputAdapter;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.GroupeScolaireMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.GroupeScolaireJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test d'integration de la couche persistence GroupeScolaire.
 * Teste le vrai adaptateur (JPA + mapper + output adapter) contre une base H2 en memoire.
 */
@SpringBootTest
@Transactional

class GroupeScolairePersistenceIntegrationTest {

    @Autowired
    private GroupeScolaireOutputPort groupeScolaireOutputPort;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void savePuisFindByIdDoitRetournerLeMemeGroupeScolaire() {
        GroupeScolaire groupe = new GroupeScolaire(
                new Id(ID_1), "GS-001", "Groupe Scolaire Centre", "Centre",
                StatutGroupeScolaire.ACTIF
        );

        groupeScolaireOutputPort.save(groupe);

        Optional<GroupeScolaire> retrouve = groupeScolaireOutputPort.findById(new Id(ID_1));

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().id()).isEqualTo(new Id(ID_1));
        assertThat(retrouve.get().code()).isEqualTo("GS-001");
        assertThat(retrouve.get().nomOfficiel()).isEqualTo("Groupe Scolaire Centre");
        assertThat(retrouve.get().nomUsuel()).isEqualTo("Centre");
        assertThat(retrouve.get().statut()).isEqualTo(StatutGroupeScolaire.ACTIF);
    }

    @Test
    void savePuisFindByCodeDoitRetournerLeGroupeScolaire() {
        GroupeScolaire groupe = new GroupeScolaire(
                new Id(ID_1), "GS-001", "Groupe Scolaire Centre", "Centre",
                StatutGroupeScolaire.ACTIF
        );

        groupeScolaireOutputPort.save(groupe);

        Optional<GroupeScolaire> retrouve = groupeScolaireOutputPort.findByCode("GS-001");

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().code()).isEqualTo("GS-001");
        assertThat(retrouve.get().nomOfficiel()).isEqualTo("Groupe Scolaire Centre");
    }

    @Test
    void findByCodeInexistantDoitRetournerVide() {
        Optional<GroupeScolaire> trouve = groupeScolaireOutputPort.findByCode("INEXISTANT");

        assertThat(trouve).isEmpty();
    }

    @Test
    void existsByIdDoitRetournerVraiApresSave() {
        GroupeScolaire groupe = new GroupeScolaire(
                new Id(ID_1), "GS-001", "Groupe Scolaire Centre", "Centre",
                StatutGroupeScolaire.ACTIF
        );

        groupeScolaireOutputPort.save(groupe);

        assertThat(groupeScolaireOutputPort.existsById(new Id(ID_1))).isTrue();
        assertThat(groupeScolaireOutputPort.existsById(new Id(UUID.randomUUID()))).isFalse();
    }

    @Test
    void deleteDoitSupprimerLeGroupeScolaire() {
        GroupeScolaire groupe = new GroupeScolaire(
                new Id(ID_1), "GS-001", "Groupe Scolaire Centre", "Centre",
                StatutGroupeScolaire.ACTIF
        );

        groupeScolaireOutputPort.save(groupe);
        groupeScolaireOutputPort.delete(groupe);

        assertThat(groupeScolaireOutputPort.findById(new Id(ID_1))).isEmpty();
        assertThat(groupeScolaireOutputPort.existsById(new Id(ID_1))).isFalse();
    }

    @Test
    void findAllDoitRetournerTousLesGroupesScolaires() {
        GroupeScolaire g1 = new GroupeScolaire(
                new Id(ID_1), "GS-001", "Groupe A", "A", StatutGroupeScolaire.ACTIF
        );
        GroupeScolaire g2 = new GroupeScolaire(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "GS-002", "Groupe B", "B", StatutGroupeScolaire.INACTIF
        );

        groupeScolaireOutputPort.save(g1);
        groupeScolaireOutputPort.save(g2);

        List<GroupeScolaire> tous = groupeScolaireOutputPort.findAll();

        assertThat(tous).hasSize(2);
        assertThat(tous).extracting(GroupeScolaire::code).containsExactlyInAnyOrder("GS-001", "GS-002");
    }

    @Test
    void findByStatutDoitFiltrerParStatut() {
        GroupeScolaire actif = new GroupeScolaire(
                new Id(ID_1), "GS-001", "Groupe A", "A", StatutGroupeScolaire.ACTIF
        );
        GroupeScolaire inactif = new GroupeScolaire(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "GS-002", "Groupe B", "B", StatutGroupeScolaire.INACTIF
        );

        groupeScolaireOutputPort.save(actif);
        groupeScolaireOutputPort.save(inactif);

        List<GroupeScolaire> actifs = groupeScolaireOutputPort.findByStatut(StatutGroupeScolaire.ACTIF);

        assertThat(actifs).hasSize(1);
        assertThat(actifs.get(0).code()).isEqualTo("GS-001");
    }
}
