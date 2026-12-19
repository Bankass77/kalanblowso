package ml.kalanblowso.organization.infrastructure.adapter.out.persistence;

import ml.kalanblowso.organization.application.port.output.UniteGeographiqueOutputPort;
import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.model.TypeUniteGeographique;
import ml.kalanblowso.organization.domain.model.UniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.infrastructure.adapter.out.UniteGeographiqueOutputAdapter;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.UniteGeographiqueMapper;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.repository.UniteGeographiqueJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test d'integration de la couche persistence UniteGeographique.
 * Teste le vrai adaptateur (JPA + mapper + output adapter) contre une base H2 en memoire.
 */
@SpringBootTest
@Transactional

class UniteGeographiquePersistenceIntegrationTest {

    @Autowired
    private UniteGeographiqueOutputPort uniteGeographiqueOutputPort;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID TYPE_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    @Test
    void savePuisFindByIdDoitRetournerLaMemeUniteGeographique() {
        UniteGeographique unite = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID), StatutUniteGeographique.ACTIVE
        );

        uniteGeographiqueOutputPort.save(unite);

        Optional<UniteGeographique> retrouve = uniteGeographiqueOutputPort.findById(new Id(ID_1));

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().id()).isEqualTo(new Id(ID_1));
        assertThat(retrouve.get().code()).isEqualTo("ML");
        assertThat(retrouve.get().nom()).isEqualTo("Mali");
        assertThat(retrouve.get().typeUniteGeographiqueId()).isEqualTo(new Id(TYPE_ID));
        assertThat(retrouve.get().statut()).isEqualTo(StatutUniteGeographique.ACTIVE);
    }

    @Test
    void savePuisFindByCodeDoitRetournerLUniteGeographique() {
        UniteGeographique unite = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID), StatutUniteGeographique.ACTIVE
        );

        uniteGeographiqueOutputPort.save(unite);

        Optional<UniteGeographique> retrouve = uniteGeographiqueOutputPort.findByCode("ML");

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().code()).isEqualTo("ML");
        assertThat(retrouve.get().nom()).isEqualTo("Mali");
    }

    @Test
    void findByCodeInexistantDoitRetournerVide() {
        Optional<UniteGeographique> trouve = uniteGeographiqueOutputPort.findByCode("INEXISTANT");

        assertThat(trouve).isEmpty();
    }

    @Test
    void existsByIdDoitRetournerVraiApresSave() {
        UniteGeographique unite = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID), StatutUniteGeographique.ACTIVE
        );

        uniteGeographiqueOutputPort.save(unite);

        assertThat(uniteGeographiqueOutputPort.existsById(new Id(ID_1))).isTrue();
        assertThat(uniteGeographiqueOutputPort.existsById(new Id(UUID.randomUUID()))).isFalse();
    }

    @Test
    void deleteDoitSupprimerLUniteGeographique() {
        UniteGeographique unite = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID), StatutUniteGeographique.ACTIVE
        );

        uniteGeographiqueOutputPort.save(unite);
        uniteGeographiqueOutputPort.delete(unite);

        assertThat(uniteGeographiqueOutputPort.findById(new Id(ID_1))).isEmpty();
        assertThat(uniteGeographiqueOutputPort.existsById(new Id(ID_1))).isFalse();
    }

    @Test
    void findAllDoitRetournerToutesLesUnitesGeographiques() {
        UniteGeographique u1 = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID), StatutUniteGeographique.ACTIVE
        );
        UniteGeographique u2 = new UniteGeographique(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "BF", "Burkina Faso", new Id(TYPE_ID), StatutUniteGeographique.INACTIVE
        );

        uniteGeographiqueOutputPort.save(u1);
        uniteGeographiqueOutputPort.save(u2);

        List<UniteGeographique> toutes = uniteGeographiqueOutputPort.findAll();

        assertThat(toutes).hasSize(2);
        assertThat(toutes).extracting(UniteGeographique::code).containsExactlyInAnyOrder("ML", "BF");
    }

    @Test
    void findByStatutDoitFiltrerParStatut() {
        UniteGeographique active = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID), StatutUniteGeographique.ACTIVE
        );
        UniteGeographique inactive = new UniteGeographique(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "BF", "Burkina Faso", new Id(TYPE_ID), StatutUniteGeographique.INACTIVE
        );

        uniteGeographiqueOutputPort.save(active);
        uniteGeographiqueOutputPort.save(inactive);

        List<UniteGeographique> actives = uniteGeographiqueOutputPort.findByStatut(StatutUniteGeographique.ACTIVE);

        assertThat(actives).hasSize(1);
        assertThat(actives.get(0).code()).isEqualTo("ML");
    }

    @Test
    void findByTypeUniteGeographiqueIdDoitFiltrerParType() {
        UniteGeographique u1 = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID), StatutUniteGeographique.ACTIVE
        );
        UniteGeographique u2 = new UniteGeographique(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "BF", "Burkina Faso", new Id(UUID.randomUUID()), StatutUniteGeographique.ACTIVE
        );

        uniteGeographiqueOutputPort.save(u1);
        uniteGeographiqueOutputPort.save(u2);

        List<UniteGeographique> parType = uniteGeographiqueOutputPort.findByTypeUniteGeographiqueId(new Id(TYPE_ID));

        assertThat(parType).hasSize(1);
        assertThat(parType.get(0).code()).isEqualTo("ML");
    }
}
