package ml.kalanblowso.organization.application.usecases;

import ml.kalanblowso.organization.application.command.ActiverDesactiverReferentielCmd;
import ml.kalanblowso.organization.application.command.CreerStatutJuridiqueCmd;
import ml.kalanblowso.organization.application.command.CreerTypeEtablissementCmd;
import ml.kalanblowso.organization.application.command.CreerTypeStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.CreerTypeUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierStatutJuridiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierTypeEtablissementCmd;
import ml.kalanblowso.organization.application.command.ModifierTypeStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ModifierTypeUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.port.output.StatutJuridiqueOutputPort;
import ml.kalanblowso.organization.application.port.output.StatutJuridiqueVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeEtablissementOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeEtablissementVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeStructureAdministrativeOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeStructureAdministrativeVersionOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeUniteGeographiqueOutputPort;
import ml.kalanblowso.organization.application.port.output.TypeUniteGeographiqueVersionOutputPort;
import ml.kalanblowso.organization.domain.dto.ReferentielDto;
import ml.kalanblowso.organization.domain.model.StatutJuridique;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.model.TypeEtablissement;
import ml.kalanblowso.organization.domain.model.TypeStructureAdministrative;
import ml.kalanblowso.organization.domain.model.TypeUniteGeographique;
import ml.kalanblowso.organization.domain.vo.Id;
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
class ReferentielInputPortTest {

    @Mock
    private TypeEtablissementOutputPort typeEtablissementOutputPort;

    @Mock
    private TypeStructureAdministrativeOutputPort typeStructureAdministrativeOutputPort;

    @Mock
    private TypeUniteGeographiqueOutputPort typeUniteGeographiqueOutputPort;

    @Mock
    private StatutJuridiqueOutputPort statutJuridiqueOutputPort;

    @Mock
    private TypeEtablissementVersionOutputPort typeEtablissementVersionOutputPort;

    @Mock
    private TypeStructureAdministrativeVersionOutputPort typeStructureAdministrativeVersionOutputPort;

    @Mock
    private TypeUniteGeographiqueVersionOutputPort typeUniteGeographiqueVersionOutputPort;

    @Mock
    private StatutJuridiqueVersionOutputPort statutJuridiqueVersionOutputPort;

    @InjectMocks
    private ml.kalanblowso.organization.application.port.input.ReferentielInputPort useCase;

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void creerTypeEtablissementShouldSaveAndReturnId() {
        CreerTypeEtablissementCmd cmd = new CreerTypeEtablissementCmd(
                "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );

        Id result = useCase.creerTypeEtablissement(cmd);

        assertThat(result).isNotNull();
        verify(typeEtablissementOutputPort).save(any(TypeEtablissement.class));
        verify(typeEtablissementVersionOutputPort).save(any());
    }

    @Test
    void creerStatutJuridiqueShouldSaveAndReturnId() {
        CreerStatutJuridiqueCmd cmd = new CreerStatutJuridiqueCmd(
                "PUB", "Public", "Etablissement public",
                StatutReference.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );

        Id result = useCase.creerStatutJuridique(cmd);

        assertThat(result).isNotNull();
        verify(statutJuridiqueOutputPort).save(any(StatutJuridique.class));
    }

    @Test
    void creerTypeStructureAdministrativeShouldSaveAndReturnId() {
        CreerTypeStructureAdministrativeCmd cmd = new CreerTypeStructureAdministrativeCmd(
                "MIN", "Ministere", "Ministere de l'Education",
                StatutReference.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );

        Id result = useCase.creerTypeStructureAdministrative(cmd);

        assertThat(result).isNotNull();
        verify(typeStructureAdministrativeOutputPort).save(any(TypeStructureAdministrative.class));
        verify(typeStructureAdministrativeVersionOutputPort).save(any());
    }

    @Test
    void creerTypeUniteGeographiqueShouldSaveAndReturnId() {
        CreerTypeUniteGeographiqueCmd cmd = new CreerTypeUniteGeographiqueCmd(
                "PAYS", "Pays", "Niveau pays",
                StatutReference.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );

        Id result = useCase.creerTypeUniteGeographique(cmd);

        assertThat(result).isNotNull();
        verify(typeUniteGeographiqueOutputPort).save(any(TypeUniteGeographique.class));
        verify(typeUniteGeographiqueVersionOutputPort).save(any());
    }

    @Test
    void modifierTypeEtablissementShouldSaveModifiedVersion() {
        TypeEtablissement existant = new TypeEtablissement(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );

        when(typeEtablissementOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        ModifierTypeEtablissementCmd cmd = new ModifierTypeEtablissementCmd(
                new Id(ID_1), "ECOLE2", "Ecole 2", "Ecole 2 primaire",
                StatutReference.INACTIVE,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        useCase.modifierTypeEtablissement(cmd);

        verify(typeEtablissementOutputPort).save(any(TypeEtablissement.class));
        verify(typeEtablissementVersionOutputPort).save(any());
    }

    @Test
    void modifierTypeEtablissementShouldThrowWhenNotFound() {
        when(typeEtablissementOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());

        ModifierTypeEtablissementCmd cmd = new ModifierTypeEtablissementCmd(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        assertThatThrownBy(() -> useCase.modifierTypeEtablissement(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Type d'etablissement introuvable");
    }

    @Test
    void activerDesactiverReferentielShouldDeactivateTypeEtablissement() {
        TypeEtablissement existant = new TypeEtablissement(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );

        when(typeEtablissementOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        ActiverDesactiverReferentielCmd cmd = new ActiverDesactiverReferentielCmd(
                new Id(ID_1), false,
                UUID.randomUUID(), "desactivation", "DEACTIVATE"
        );

        useCase.activerDesactiverReferentiel(cmd);

        verify(typeEtablissementOutputPort).save(argThat(te ->
                te.statut() == StatutReference.INACTIVE
        ));
    }

    @Test
    void activerDesactiverReferentielShouldThrowWhenNotFound() {
        when(typeEtablissementOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());
        when(typeStructureAdministrativeOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());
        when(typeUniteGeographiqueOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());
        when(statutJuridiqueOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());

        ActiverDesactiverReferentielCmd cmd = new ActiverDesactiverReferentielCmd(
                new Id(ID_1), true,
                UUID.randomUUID(), "activation", "ACTIVATE"
        );

        assertThatThrownBy(() -> useCase.activerDesactiverReferentiel(cmd))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Referentiel introuvable");
    }

    @Test
    void getReferentielParIdShouldReturnDtoFromTypeEtablissement() {
        TypeEtablissement existant = new TypeEtablissement(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );

        when(typeEtablissementOutputPort.findById(new Id(ID_1))).thenReturn(Optional.of(existant));

        ReferentielDto dto = useCase.getReferentielParId(new Id(ID_1));

        assertThat(dto.id()).isEqualTo(new Id(ID_1));
        assertThat(dto.code()).isEqualTo("ECOLE");
        assertThat(dto.libelle()).isEqualTo("Ecole");
        assertThat(dto.statut()).isEqualTo(StatutReference.ACTIVE);
    }

    @Test
    void getReferentielParIdShouldThrowWhenNotFoundInAny() {
        when(typeEtablissementOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());
        when(typeStructureAdministrativeOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());
        when(typeUniteGeographiqueOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());
        when(statutJuridiqueOutputPort.findById(new Id(ID_1))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.getReferentielParId(new Id(ID_1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Referentiel introuvable");
    }

    @Test
    void getReferentielParCodeShouldReturnDtoForTypeEtablissement() {
        TypeEtablissement existant = new TypeEtablissement(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );

        when(typeEtablissementOutputPort.findByCode("ECOLE")).thenReturn(Optional.of(existant));

        ReferentielDto dto = useCase.getReferentielParCode("ECOLE", "TYPE_ETABLISSEMENT");

        assertThat(dto.code()).isEqualTo("ECOLE");
        assertThat(dto.libelle()).isEqualTo("Ecole");
    }

    @Test
    void getReferentielParCodeShouldThrowOnUnknownType() {
        assertThatThrownBy(() -> useCase.getReferentielParCode("ECOLE", "TYPE_INCONNU"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Type de referentiel inconnu");
    }

    @Test
    void listerReferentielsShouldReturnAllForType() {
        TypeEtablissement ecole = new TypeEtablissement(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );
        TypeEtablissement lycee = new TypeEtablissement(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "LYCEE", "Lycee", "Lycee general",
                StatutReference.INACTIVE
        );

        when(typeEtablissementOutputPort.findAll()).thenReturn(List.of(ecole, lycee));

        List<ReferentielDto> dtos = useCase.listerReferentiels("TYPE_ETABLISSEMENT");

        assertThat(dtos).hasSize(2);
        assertThat(dtos).extracting(ReferentielDto::code).containsExactlyInAnyOrder("ECOLE", "LYCEE");
    }

    @Test
    void listerReferentielsShouldThrowOnUnknownType() {
        assertThatThrownBy(() -> useCase.listerReferentiels("TYPE_INCONNU"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Type de referentiel inconnu");
    }

    @Test
    void listerReferentielsActifsShouldFilterByStatutActive() {
        TypeEtablissement actif = new TypeEtablissement(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );
        TypeEtablissement inactif = new TypeEtablissement(
                new Id(UUID.fromString("22222222-2222-2222-2222-222222222222")),
                "LYCEE", "Lycee", "Lycee general",
                StatutReference.INACTIVE
        );

        when(typeEtablissementOutputPort.findByStatut(StatutReference.ACTIVE))
                .thenReturn(List.of(actif));

        List<ReferentielDto> dtos = useCase.listerReferentielsActifs("TYPE_ETABLISSEMENT");

        assertThat(dtos).hasSize(1);
        assertThat(dtos.get(0).statut()).isEqualTo(StatutReference.ACTIVE);
    }
}
