package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.application.command.CreerUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.port.output.UniteGeographiqueOutputPort;
import ml.kalanblowso.organization.application.port.output.UniteGeographiqueVersionOutputPort;
import ml.kalanblowso.organization.domain.dto.UniteGeographiqueDto;
import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import ml.kalanblowso.organization.domain.model.UniteGeographique;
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
class UniteGeographiqueInputPortTest {

    @Mock
    private UniteGeographiqueOutputPort uniteGeographiqueOutputPort;

    @Mock
    private UniteGeographiqueVersionOutputPort uniteGeographiqueVersionOutputPort;

    @InjectMocks
    private ml.kalanblowso.organization.application.port.input.UniteGeographiqueInputPort useCase;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID TYPE_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    @Test
    void creerUniteGeographiqueShouldSaveAndReturnId() {
        CreerUniteGeographiqueCmd cmd = new CreerUniteGeographiqueCmd(
                "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );

        Id result = useCase.creerUniteGeographique(cmd);

        assertThat(result).isNotNull();
        verify(uniteGeographiqueOutputPort).save(any(UniteGeographique.class));
        verify(uniteGeographiqueVersionOutputPort).save(any());
    }

    @Test
    void creerUniteGeographiqueShouldRejectNullTypeUniteGeographiqueId() {
        CreerUniteGeographiqueCmd cmd = new CreerUniteGeographiqueCmd(
                "ML", "Mali", null,
                StatutUniteGeographique.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );

        assertThatThrownBy(() -> useCase.creerUniteGeographique(cmd))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void modifierUniteGeographiqueShouldSaveModifiedVersion() {
        UniteGeographique existant = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE
        );

        when(uniteGeographiqueOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        ModifierUniteGeographiqueCmd cmd = new ModifierUniteGeographiqueCmd(
                new Id(ID_1), "ML", "Mali Nouveau", new Id(TYPE_ID),
                StatutUniteGeographique.INACTIVE,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        useCase.modifierUniteGeographique(cmd);

        verify(uniteGeographiqueOutputPort).save(any(UniteGeographique.class));
        verify(uniteGeographiqueVersionOutputPort).save(any());
    }

    @Test
    void modifierUniteGeographiqueShouldThrowWhenNotFound() {
        when(uniteGeographiqueOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());

        ModifierUniteGeographiqueCmd cmd = new ModifierUniteGeographiqueCmd(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        assertThatThrownBy(() -> useCase.modifierUniteGeographique(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unite geographique introuvable");
    }

    @Test
    void supprimerUniteGeographiqueShouldDeleteWhenExists() {
        when(uniteGeographiqueOutputPort.existsById(new Id(ID_1))).thenReturn(true);

        useCase.supprimerUniteGeographique(new Id(ID_1));

        verify(uniteGeographiqueOutputPort).deleteById(new Id(ID_1));
    }

    @Test
    void supprimerUniteGeographiqueShouldThrowWhenNotExists() {
        when(uniteGeographiqueOutputPort.existsById(new Id(ID_1))).thenReturn(false);
        Id id = new Id(ID_1);

        assertThatThrownBy(() -> useCase.supprimerUniteGeographique(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unite geographique introuvable");
    }

    @Test
    void changerStatutUniteGeographiqueShouldSaveWithNewStatut() {
        UniteGeographique existant = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE
        );

        when(uniteGeographiqueOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        ChangerStatutUniteGeographiqueCmd cmd = new ChangerStatutUniteGeographiqueCmd(
                new Id(ID_1), StatutUniteGeographique.INACTIVE,
                UUID.randomUUID(), "desactivation", "CHANGE_STATUS"
        );

        useCase.changerStatutUniteGeographique(cmd);

        verify(uniteGeographiqueOutputPort).save(argThat(u ->
                u.statut() == StatutUniteGeographique.INACTIVE &&
                u.id().equals(new Id(ID_1))
        ));
        verify(uniteGeographiqueVersionOutputPort).save(any());
    }

    @Test
    void getUniteGeographiqueParIdShouldReturnDto() {
        UniteGeographique existant = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE
        );

        when(uniteGeographiqueOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        UniteGeographiqueDto dto = useCase.getUniteGeographiqueParId(new Id(ID_1));

        assertThat(dto.id()).isEqualTo(new Id(ID_1));
        assertThat(dto.code()).isEqualTo("ML");
        assertThat(dto.nom()).isEqualTo("Mali");
        assertThat(dto.statut()).isEqualTo(StatutUniteGeographique.ACTIVE);
    }

    @Test
    void getUniteGeographiqueParIdShouldThrowWhenNotFound() {
        when(uniteGeographiqueOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());
        Id id = new Id(ID_1);

        assertThatThrownBy(() -> useCase.getUniteGeographiqueParId(id))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unite geographique introuvable");
    }

    @Test
    void getUniteGeographiqueParCodeShouldReturnDto() {
        UniteGeographique existant = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE
        );

        when(uniteGeographiqueOutputPort.findByCode("ML")).thenReturn(Optional.of(existant));

        UniteGeographiqueDto dto = useCase.getUniteGeographiqueParCode("ML");

        assertThat(dto.code()).isEqualTo("ML");
        assertThat(dto.nom()).isEqualTo("Mali");
    }

    @Test
    void listerUnitesGeographiquesShouldReturnAll() {
        UniteGeographique u1 = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE
        );
        UniteGeographique u2 = new UniteGeographique(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "BF", "Burkina Faso", new Id(TYPE_ID),
                StatutUniteGeographique.INACTIVE
        );

        PageResult<UniteGeographique> page = PageResult.of(List.of(u1, u2), 2, 0, 20);
        when(uniteGeographiqueOutputPort.findAll(any(PageRequest.class))).thenReturn(page);

        PageResult<UniteGeographiqueDto> dtos = useCase.listerUnitesGeographiques(PageRequest.of(0, 20));

        assertThat(dtos.getContent()).hasSize(2);
        assertThat(dtos.getContent()).extracting(UniteGeographiqueDto::code).containsExactlyInAnyOrder("ML", "BF");
        assertThat(dtos.getTotal()).isEqualTo(2);
    }

    @Test
    void listerUnitesGeographiquesParTypeShouldFilter() {
        UniteGeographique mali = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE
        );

        when(uniteGeographiqueOutputPort.findByTypeUniteGeographiqueId(new Id(TYPE_ID)))
                .thenReturn(List.of(mali));

        List<UniteGeographiqueDto> dtos = useCase.listerUnitesGeographiquesParType(new Id(TYPE_ID));

        assertThat(dtos).hasSize(1);
        assertThat(dtos.get(0).code()).isEqualTo("ML");
    }

    @Test
    void listerUnitesGeographiquesParStatutShouldFilter() {
        UniteGeographique active = new UniteGeographique(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE
        );

        when(uniteGeographiqueOutputPort.findByStatut(StatutUniteGeographique.ACTIVE))
                .thenReturn(List.of(active));

        List<UniteGeographiqueDto> dtos = useCase.listerUnitesGeographiquesParStatut("ACTIVE");

        assertThat(dtos).hasSize(1);
        assertThat(dtos.get(0).statut()).isEqualTo(StatutUniteGeographique.ACTIVE);
    }

    @Test
    void listerUnitesGeographiquesParStatutShouldThrowOnInvalidStatut() {
        assertThatThrownBy(() -> useCase.listerUnitesGeographiquesParStatut("INVALID"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
