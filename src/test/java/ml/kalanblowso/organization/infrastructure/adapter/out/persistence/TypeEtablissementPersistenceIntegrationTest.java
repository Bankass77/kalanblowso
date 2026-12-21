package ml.kalanblowso.organization.infrastructure.adapter.out.persistence;

import ml.kalanblowso.organization.application.port.output.TypeEtablissementOutputPort;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.model.TypeEtablissement;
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
 * Test d'integration de la couche persistence TypeEtablissement.
 */
@SpringBootTest
@Transactional

class TypeEtablissementPersistenceIntegrationTest {

    @Autowired
    private TypeEtablissementOutputPort typeEtablissementOutputPort;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void savePuisFindByIdDoitRetournerLeMemeTypeEtablissement() {
        TypeEtablissement type = new TypeEtablissement(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );

        typeEtablissementOutputPort.save(type);

        Optional<TypeEtablissement> trouve = typeEtablissementOutputPort.findById(new Id(ID_1));

        assertThat(trouve).isPresent();
        assertThat(trouve.get().id()).isEqualTo(new Id(ID_1));
        assertThat(trouve.get().code()).isEqualTo("ECOLE");
        assertThat(trouve.get().libelle()).isEqualTo("Ecole");
        assertThat(trouve.get().description()).isEqualTo("Ecole primaire");
        assertThat(trouve.get().statut()).isEqualTo(StatutReference.ACTIVE);
    }

    @Test
    void savePuisFindByCodeDoitRetournerLeTypeEtablissement() {
        TypeEtablissement type = new TypeEtablissement(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );

        typeEtablissementOutputPort.save(type);

        Optional<TypeEtablissement> trouve = typeEtablissementOutputPort.findByCode("ECOLE");

        assertThat(trouve).isPresent();
        assertThat(trouve.get().code()).isEqualTo("ECOLE");
        assertThat(trouve.get().libelle()).isEqualTo("Ecole");
    }

    @Test
    void findByCodeInexistantDoitRetournerVide() {
        Optional<TypeEtablissement> trouve = typeEtablissementOutputPort.findByCode("INEXISTANT");

        assertThat(trouve).isEmpty();
    }

    @Test
    void existsByIdDoitRetournerVraiApresSave() {
        TypeEtablissement type = new TypeEtablissement(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );

        typeEtablissementOutputPort.save(type);

        assertThat(typeEtablissementOutputPort.existsById(new Id(ID_1))).isTrue();
        assertThat(typeEtablissementOutputPort.existsById(new Id(UUID.randomUUID()))).isFalse();
    }

    @Test
    void deleteDoitSupprimerLeTypeEtablissement() {
        TypeEtablissement type = new TypeEtablissement(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );

        typeEtablissementOutputPort.save(type);
        typeEtablissementOutputPort.delete(type);

        assertThat(typeEtablissementOutputPort.findById(new Id(ID_1))).isEmpty();
        assertThat(typeEtablissementOutputPort.existsById(new Id(ID_1))).isFalse();
    }

    @Test
    void findAllDoitRetournerTousLesTypesEtablissement() {
        TypeEtablissement t1 = new TypeEtablissement(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );
        TypeEtablissement t2 = new TypeEtablissement(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "LYCEE", "Lycee", "Lycee general",
                StatutReference.INACTIVE
        );

        typeEtablissementOutputPort.save(t1);
        typeEtablissementOutputPort.save(t2);

        PageResult<TypeEtablissement> tous = typeEtablissementOutputPort.findAll(PageRequest.of(0, 20));

        assertThat(tous.getContent()).hasSize(2);
        assertThat(tous.getContent()).extracting(TypeEtablissement::code).containsExactlyInAnyOrder("ECOLE", "LYCEE");
    }

    @Test
    void findByStatutDoitFiltrerParStatut() {
        TypeEtablissement active = new TypeEtablissement(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );
        TypeEtablissement inactive = new TypeEtablissement(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "LYCEE", "Lycee", "Lycee general",
                StatutReference.INACTIVE
        );

        typeEtablissementOutputPort.save(active);
        typeEtablissementOutputPort.save(inactive);

        List<TypeEtablissement> actives = typeEtablissementOutputPort.findByStatut(StatutReference.ACTIVE);

        assertThat(actives).hasSize(1);
        assertThat(actives.get(0).code()).isEqualTo("ECOLE");
    }
}
