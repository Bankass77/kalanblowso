package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.application.command.CreerEtablissementCmd;
import ml.kalanblowso.organization.application.command.ModifierEtablissementCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutEtablissementCmd;
import ml.kalanblowso.organization.application.port.output.EtablissementOutputPort;
import ml.kalanblowso.organization.application.port.output.EtablissementVersionOutputPort;
import ml.kalanblowso.organization.domain.dto.EtablissementDto;
import ml.kalanblowso.organization.domain.model.Etablissement;
import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;
import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EtablissementInputPortTest {

    @Mock
    private EtablissementOutputPort etablissementOutputPort;

    @Mock
    private EtablissementVersionOutputPort etablissementVersionOutputPort;

    @InjectMocks
    private ml.kalanblowso.organization.application.port.input.EtablissementInputPort useCase;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID TYPE_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID STATUT_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

    @Test
    void creerEtablissementShouldSaveAndReturnId() {
        CreerEtablissementCmd cmd = new CreerEtablissementCmd(
                "ETB-001", "Ecole Jules Ferry", "Jules Ferry",
                "15 rue de la Paix", 48.8566, 2.3522,
                new Id(TYPE_ID), new Id(STATUT_ID),
                StatutEtablissement.ACTIF,
                UUID.randomUUID(), "creation", "CREATE"
        );

        Id result = useCase.creerEtablissement(cmd);

        assertThat(result).isNotNull();
        verify(etablissementOutputPort).save(any(Etablissement.class));
        verify(etablissementVersionOutputPort).save(any());
    }

    @Test
    void creerEtablissementShouldRejectNullTypeEtablissementId() {
        CreerEtablissementCmd cmd = new CreerEtablissementCmd(
                "ETB-001", "Ecole", null,
                "Adresse", null, null,
                null, new Id(STATUT_ID),
                StatutEtablissement.ACTIF,
                UUID.randomUUID(), "creation", "CREATE"
        );

        assertThatThrownBy(() -> useCase.creerEtablissement(cmd))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void modifierEtablissementShouldSaveModifiedVersion() {
        Etablissement existant = new Etablissement(
                new Id(ID_1), "ETB-001", "Ancien Nom", "Ancien",
                "Ancienne adresse", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );

        when(etablissementOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        ModifierEtablissementCmd cmd = new ModifierEtablissementCmd(
                new Id(ID_1), "ETB-002", "Nouveau Nom", "Nouveau",
                "Nouvelle adresse", 48.8566, 2.3522,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.SUSPENDU,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        useCase.modifierEtablissement(cmd);

        verify(etablissementOutputPort).save(any(Etablissement.class));
        verify(etablissementVersionOutputPort).save(any());
    }

    @Test
    void modifierEtablissementShouldThrowWhenNotFound() {
        when(etablissementOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());

        ModifierEtablissementCmd cmd = new ModifierEtablissementCmd(
                new Id(ID_1), "ETB-001", "Nom", "Usuel",
                "Adresse", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        assertThatThrownBy(() -> useCase.modifierEtablissement(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Etablissement introuvable");
    }

    @Test
    void supprimerEtablissementShouldDeleteWhenExists() {
        when(etablissementOutputPort.existsById(new Id(ID_1))).thenReturn(true);

        useCase.supprimerEtablissement(new Id(ID_1));

        verify(etablissementOutputPort).deleteById(new Id(ID_1));
    }

    @Test
    void supprimerEtablissementShouldThrowWhenNotExists() {
        when(etablissementOutputPort.existsById(new Id(ID_1))).thenReturn(false);
        Id id = new Id(ID_1);

        assertThatThrownBy(() -> useCase.supprimerEtablissement(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Etablissement introuvable");
    }

    @Test
    void changerStatutEtablissementShouldSaveWithNewStatut() {
        Etablissement existant = new Etablissement(
                new Id(ID_1), "ETB-001", "Ecole", null,
                "Adresse", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );

        when(etablissementOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        ChangerStatutEtablissementCmd cmd = new ChangerStatutEtablissementCmd(
                new Id(ID_1), StatutEtablissement.FERME,
                UUID.randomUUID(), "fermeture", "CHANGE_STATUS"
        );

        useCase.changerStatutEtablissement(cmd);

        verify(etablissementOutputPort).save(argThat(e ->
                e.statut() == StatutEtablissement.FERME &&
                e.id().equals(new Id(ID_1))
        ));
        verify(etablissementVersionOutputPort).save(any());
    }

    @Test
    void getEtablissementParIdShouldReturnDto() {
        Etablissement existant = new Etablissement(
                new Id(ID_1), "ETB-001", "Ecole Jules Ferry", "Jules Ferry",
                "15 rue de la Paix", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );

        when(etablissementOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        EtablissementDto dto = useCase.getEtablissementParId(new Id(ID_1));

        assertThat(dto.id()).isEqualTo(new Id(ID_1));
        assertThat(dto.code()).isEqualTo("ETB-001");
        assertThat(dto.nomOfficiel()).isEqualTo("Ecole Jules Ferry");
        assertThat(dto.statut()).isEqualTo(StatutEtablissement.ACTIF);
    }

    @Test
    void getEtablissementParIdShouldThrowWhenNotFound() {
        when(etablissementOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());
        Id id = new Id(ID_1);

        assertThatThrownBy(() -> useCase.getEtablissementParId(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Etablissement introuvable");
    }

    @Test
    void getEtablissementParCodeShouldReturnDto() {
        Etablissement existant = new Etablissement(
                new Id(ID_1), "ETB-001", "Ecole Jules Ferry", "Jules Ferry",
                "15 rue de la Paix", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );

        when(etablissementOutputPort.findByCode("ETB-001")).thenReturn(Optional.of(existant));

        EtablissementDto dto = useCase.getEtablissementParCode("ETB-001");

        assertThat(dto.code()).isEqualTo("ETB-001");
        assertThat(dto.nomOfficiel()).isEqualTo("Ecole Jules Ferry");
    }

    @Test
    void listerEtablissementsShouldReturnAll() {
        Etablissement e1 = new Etablissement(
                new Id(ID_1), "ETB-001", "Ecole A", "A",
                "Adresse A", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );
        Etablissement e2 = new Etablissement(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "ETB-002", "Ecole B", "B",
                "Adresse B", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.SUSPENDU
        );

        PageResult<Etablissement> page = PageResult.of(List.of(e1, e2), 2, 0, 20);
        when(etablissementOutputPort.findAll(any(PageRequest.class))).thenReturn(page);

        PageResult<EtablissementDto> dtos = useCase.listerEtablissements(PageRequest.of(0, 20));

        assertThat(dtos.getContent()).hasSize(2);
        assertThat(dtos.getContent()).extracting(EtablissementDto::code).containsExactlyInAnyOrder("ETB-001", "ETB-002");
        assertThat(dtos.getTotal()).isEqualTo(2);
    }

    @Test
    void listerEtablissementsParStatutShouldFilter() {
        Etablissement actif = new Etablissement(
                new Id(ID_1), "ETB-001", "Ecole A", "A",
                "Adresse A", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );

        when(etablissementOutputPort.findByStatut(StatutEtablissement.ACTIF))
                .thenReturn(List.of(actif));

        List<EtablissementDto> dtos = useCase.listerEtablissementsParStatut("ACTIF");

        assertThat(dtos).hasSize(1);
        assertThat(dtos.get(0).statut()).isEqualTo(StatutEtablissement.ACTIF);
    }

    @Test
    void listerEtablissementsParStatutShouldThrowOnInvalidStatut() {
        assertThatThrownBy(() -> useCase.listerEtablissementsParStatut("INVALID"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
