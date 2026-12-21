package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.application.command.CreerStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ModifierStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.port.output.StructureAdministrativeOutputPort;
import ml.kalanblowso.organization.application.port.output.StructureAdministrativeVersionOutputPort;
import ml.kalanblowso.organization.domain.dto.StructureAdministrativeDto;
import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import ml.kalanblowso.organization.domain.model.StructureAdministrative;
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
class StructureAdministrativeInputPortTest {

    @Mock
    private StructureAdministrativeOutputPort structureAdministrativeOutputPort;

    @Mock
    private StructureAdministrativeVersionOutputPort structureAdministrativeVersionOutputPort;

    @InjectMocks
    private ml.kalanblowso.organization.application.port.input.StructureAdministrativeInputPort useCase;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID TYPE_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    @Test
    void creerStructureAdministrativeShouldSaveAndReturnId() {
        CreerStructureAdministrativeCmd cmd = new CreerStructureAdministrativeCmd(
                "DIR-REG", "Direction Regionale", new Id(TYPE_ID),
                StatutStructureAdministrative.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );

        Id result = useCase.creerStructureAdministrative(cmd);

        assertThat(result).isNotNull();
        verify(structureAdministrativeOutputPort).save(any(StructureAdministrative.class));
        verify(structureAdministrativeVersionOutputPort).save(any());
    }

    @Test
    void creerStructureAdministrativeShouldRejectNullTypeStructureAdministrativeId() {
        CreerStructureAdministrativeCmd cmd = new CreerStructureAdministrativeCmd(
                "DIR-REG", "Direction Regionale", null,
                StatutStructureAdministrative.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );

        assertThatThrownBy(() -> useCase.creerStructureAdministrative(cmd))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void modifierStructureAdministrativeShouldSaveModifiedVersion() {
        StructureAdministrative existant = new StructureAdministrative(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );

        when(structureAdministrativeOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        ModifierStructureAdministrativeCmd cmd = new ModifierStructureAdministrativeCmd(
                new Id(ID_1), "DIR-REG2", "Direction Regionale 2",
                new Id(TYPE_ID), StatutStructureAdministrative.INACTIVE,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        useCase.modifierStructureAdministrative(cmd);

        verify(structureAdministrativeOutputPort).save(any(StructureAdministrative.class));
        verify(structureAdministrativeVersionOutputPort).save(any());
    }

    @Test
    void modifierStructureAdministrativeShouldThrowWhenNotFound() {
        when(structureAdministrativeOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());

        ModifierStructureAdministrativeCmd cmd = new ModifierStructureAdministrativeCmd(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        assertThatThrownBy(() -> useCase.modifierStructureAdministrative(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Structure administrative introuvable");
    }

    @Test
    void supprimerStructureAdministrativeShouldDeleteWhenExists() {
        when(structureAdministrativeOutputPort.existsById(new Id(ID_1))).thenReturn(true);

        useCase.supprimerStructureAdministrative(new Id(ID_1));

        verify(structureAdministrativeOutputPort).deleteById(new Id(ID_1));
    }

    @Test
    void supprimerStructureAdministrativeShouldThrowWhenNotExists() {
        when(structureAdministrativeOutputPort.existsById(new Id(ID_1))).thenReturn(false);
        Id id = new Id(ID_1);

        assertThatThrownBy(() -> useCase.supprimerStructureAdministrative(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Structure administrative introuvable");
    }

    @Test
    void changerStatutStructureAdministrativeShouldSaveWithNewStatut() {
        StructureAdministrative existant = new StructureAdministrative(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );

        when(structureAdministrativeOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        ChangerStatutStructureAdministrativeCmd cmd = new ChangerStatutStructureAdministrativeCmd(
                new Id(ID_1), StatutStructureAdministrative.INACTIVE,
                UUID.randomUUID(), "desactivation", "CHANGE_STATUS"
        );

        useCase.changerStatutStructureAdministrative(cmd);

        verify(structureAdministrativeOutputPort).save(argThat(s ->
                s.statut() == StatutStructureAdministrative.INACTIVE &&
                s.id().equals(new Id(ID_1))
        ));
        verify(structureAdministrativeVersionOutputPort).save(any());
    }

    @Test
    void getStructureAdministrativeParIdShouldReturnDto() {
        StructureAdministrative existant = new StructureAdministrative(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );

        when(structureAdministrativeOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        StructureAdministrativeDto dto = useCase.getStructureAdministrativeParId(new Id(ID_1));

        assertThat(dto.id()).isEqualTo(new Id(ID_1));
        assertThat(dto.code()).isEqualTo("DIR-REG");
        assertThat(dto.nom()).isEqualTo("Direction Regionale");
        assertThat(dto.statut()).isEqualTo(StatutStructureAdministrative.ACTIVE);
    }

    @Test
    void getStructureAdministrativeParIdShouldThrowWhenNotFound() {
        when(structureAdministrativeOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());
        Id id = new Id(ID_1);

        assertThatThrownBy(() -> useCase.getStructureAdministrativeParId(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Structure administrative introuvable");
    }

    @Test
    void getStructureAdministrativeParCodeShouldReturnDto() {
        StructureAdministrative existant = new StructureAdministrative(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );

        when(structureAdministrativeOutputPort.findByCode("DIR-REG")).thenReturn(Optional.of(existant));

        StructureAdministrativeDto dto = useCase.getStructureAdministrativeParCode("DIR-REG");

        assertThat(dto.code()).isEqualTo("DIR-REG");
        assertThat(dto.nom()).isEqualTo("Direction Regionale");
    }

    @Test
    void listerStructuresAdministrativesShouldReturnAll() {
        StructureAdministrative s1 = new StructureAdministrative(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );
        StructureAdministrative s2 = new StructureAdministrative(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "INSP", "Inspection",
                new Id(TYPE_ID), StatutStructureAdministrative.INACTIVE
        );

        when(structureAdministrativeOutputPort.findAll(PageRequest.of(0, 20))).thenReturn(PageResult.of(List.of(s1, s2), 2, 0, 20));

        PageResult<StructureAdministrativeDto> dtos = useCase.listerStructuresAdministratives(PageRequest.of(0, 20));

        assertThat(dtos.getContent()).hasSize(2);
        assertThat(dtos.getContent()).extracting(StructureAdministrativeDto::code).containsExactlyInAnyOrder("DIR-REG", "INSP");
    }

    @Test
    void listerStructuresAdministrativesParStatutShouldFilter() {
        StructureAdministrative active = new StructureAdministrative(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );

        when(structureAdministrativeOutputPort.findByStatut(StatutStructureAdministrative.ACTIVE))
                .thenReturn(List.of(active));

        List<StructureAdministrativeDto> dtos = useCase.listerStructuresAdministrativesParStatut("ACTIVE");

        assertThat(dtos).hasSize(1);
        assertThat(dtos.get(0).statut()).isEqualTo(StatutStructureAdministrative.ACTIVE);
    }

    @Test
    void listerStructuresAdministrativesParStatutShouldThrowOnInvalidStatut() {
        assertThatThrownBy(() -> useCase.listerStructuresAdministrativesParStatut("INVALID"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
