package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.application.command.CreerGroupeScolaireCmd;
import ml.kalanblowso.organization.application.command.ModifierGroupeScolaireCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutGroupeScolaireCmd;
import ml.kalanblowso.organization.application.port.output.GroupeScolaireOutputPort;
import ml.kalanblowso.organization.application.port.output.GroupeScolaireVersionOutputPort;
import ml.kalanblowso.organization.domain.dto.GroupeScolaireDto;
import ml.kalanblowso.organization.domain.model.GroupeScolaire;
import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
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
class GroupeScolaireInputPortTest {

    @Mock
    private GroupeScolaireOutputPort groupeScolaireOutputPort;

    @Mock
    private GroupeScolaireVersionOutputPort groupeScolaireVersionOutputPort;

    @InjectMocks
    private ml.kalanblowso.organization.application.port.input.GroupeScolaireInputPort useCase;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void creerGroupeScolaireShouldSaveAndReturnId() {
        CreerGroupeScolaireCmd cmd = new CreerGroupeScolaireCmd(
                "GS-001", "Groupe Scolaire Centre", "Centre",
                StatutGroupeScolaire.ACTIF,
                UUID.randomUUID(), "creation", "CREATE"
        );

        Id result = useCase.creerGroupeScolaire(cmd);

        assertThat(result).isNotNull();
        verify(groupeScolaireOutputPort).save(any(GroupeScolaire.class));
        verify(groupeScolaireVersionOutputPort).save(any());
    }

    @Test
    void modifierGroupeScolaireShouldSaveModifiedVersion() {
        GroupeScolaire existant = new GroupeScolaire(
                new Id(ID_1), "GS-001", "Ancien Nom", "Ancien",
                StatutGroupeScolaire.ACTIF
        );

        when(groupeScolaireOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        ModifierGroupeScolaireCmd cmd = new ModifierGroupeScolaireCmd(
                new Id(ID_1), "GS-002", "Nouveau Nom", "Nouveau",
                StatutGroupeScolaire.INACTIF,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        useCase.modifierGroupeScolaire(cmd);

        verify(groupeScolaireOutputPort).save(any(GroupeScolaire.class));
        verify(groupeScolaireVersionOutputPort).save(any());
    }

    @Test
    void modifierGroupeScolaireShouldThrowWhenNotFound() {
        when(groupeScolaireOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());

        ModifierGroupeScolaireCmd cmd = new ModifierGroupeScolaireCmd(
                new Id(ID_1), "GS-001", "Nom", "Usuel",
                StatutGroupeScolaire.ACTIF,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        assertThatThrownBy(() -> useCase.modifierGroupeScolaire(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Groupe scolaire introuvable");
    }

    @Test
    void supprimerGroupeScolaireShouldDeleteWhenExists() {
        when(groupeScolaireOutputPort.existsById(new Id(ID_1))).thenReturn(true);

        useCase.supprimerGroupeScolaire(new Id(ID_1));

        verify(groupeScolaireOutputPort).deleteById(new Id(ID_1));
    }

    @Test
    void supprimerGroupeScolaireShouldThrowWhenNotExists() {
        when(groupeScolaireOutputPort.existsById(new Id(ID_1))).thenReturn(false);
        Id id = new Id(ID_1);

        assertThatThrownBy(() -> useCase.supprimerGroupeScolaire(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Groupe scolaire introuvable");
    }

    @Test
    void changerStatutGroupeScolaireShouldSaveWithNewStatut() {
        GroupeScolaire existant = new GroupeScolaire(
                new Id(ID_1), "GS-001", "Groupe", null,
                StatutGroupeScolaire.ACTIF
        );

        when(groupeScolaireOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        ChangerStatutGroupeScolaireCmd cmd = new ChangerStatutGroupeScolaireCmd(
                new Id(ID_1), StatutGroupeScolaire.INACTIF,
                UUID.randomUUID(), "desactivation", "CHANGE_STATUS"
        );

        useCase.changerStatutGroupeScolaire(cmd);

        verify(groupeScolaireOutputPort).save(argThat(g ->
                g.statut() == StatutGroupeScolaire.INACTIF &&
                g.id().equals(new Id(ID_1))
        ));
        verify(groupeScolaireVersionOutputPort).save(any());
    }

    @Test
    void getGroupeScolaireParIdShouldReturnDto() {
        GroupeScolaire existant = new GroupeScolaire(
                new Id(ID_1), "GS-001", "Groupe Scolaire Centre", "Centre",
                StatutGroupeScolaire.ACTIF
        );

        when(groupeScolaireOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        GroupeScolaireDto dto = useCase.getGroupeScolaireParId(new Id(ID_1));

        assertThat(dto.id()).isEqualTo(new Id(ID_1));
        assertThat(dto.code()).isEqualTo("GS-001");
        assertThat(dto.nomOfficiel()).isEqualTo("Groupe Scolaire Centre");
        assertThat(dto.statut()).isEqualTo(StatutGroupeScolaire.ACTIF);
    }

    @Test
    void getGroupeScolaireParIdShouldThrowWhenNotFound() {
        when(groupeScolaireOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());
        Id id = new Id(ID_1);

        assertThatThrownBy(() -> useCase.getGroupeScolaireParId(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Groupe scolaire introuvable");
    }

    @Test
    void getGroupeScolaireParCodeShouldReturnDto() {
        GroupeScolaire existant = new GroupeScolaire(
                new Id(ID_1), "GS-001", "Groupe Scolaire Centre", "Centre",
                StatutGroupeScolaire.ACTIF
        );

        when(groupeScolaireOutputPort.findByCode("GS-001")).thenReturn(Optional.of(existant));

        GroupeScolaireDto dto = useCase.getGroupeScolaireParCode("GS-001");

        assertThat(dto.code()).isEqualTo("GS-001");
        assertThat(dto.nomOfficiel()).isEqualTo("Groupe Scolaire Centre");
    }

    @Test
    void listerGroupesScolairesShouldReturnAll() {
        GroupeScolaire g1 = new GroupeScolaire(
                new Id(ID_1), "GS-001", "Groupe A", "A",
                StatutGroupeScolaire.ACTIF
        );
        GroupeScolaire g2 = new GroupeScolaire(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "GS-002", "Groupe B", "B",
                StatutGroupeScolaire.INACTIF
        );

        PageResult<GroupeScolaire> page = PageResult.of(List.of(g1, g2), 2, 0, 20);
        when(groupeScolaireOutputPort.findAll(any(PageRequest.class))).thenReturn(page);

        PageResult<GroupeScolaireDto> dtos = useCase.listerGroupesScolaires(PageRequest.of(0, 20));

        assertThat(dtos.getContent()).hasSize(2);
        assertThat(dtos.getContent()).extracting(GroupeScolaireDto::code).containsExactlyInAnyOrder("GS-001", "GS-002");
        assertThat(dtos.getTotal()).isEqualTo(2);
    }

    @Test
    void listerGroupesScolairesParStatutShouldFilter() {
        GroupeScolaire actif = new GroupeScolaire(
                new Id(ID_1), "GS-001", "Groupe A", "A",
                StatutGroupeScolaire.ACTIF
        );

        when(groupeScolaireOutputPort.findByStatut(StatutGroupeScolaire.ACTIF))
                .thenReturn(List.of(actif));

        List<GroupeScolaireDto> dtos = useCase.listerGroupesScolairesParStatut("ACTIF");

        assertThat(dtos).hasSize(1);
        assertThat(dtos.get(0).statut()).isEqualTo(StatutGroupeScolaire.ACTIF);
    }

    @Test
    void listerGroupesScolairesParStatutShouldThrowOnInvalidStatut() {
        assertThatThrownBy(() -> useCase.listerGroupesScolairesParStatut("INVALID"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
