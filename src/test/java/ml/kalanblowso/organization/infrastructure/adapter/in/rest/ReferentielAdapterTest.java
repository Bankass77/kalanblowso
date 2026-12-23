package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import ml.kalanblowso.organization.application.usecases.ReferentielUseCase;
import ml.kalanblowso.organization.application.command.CreerTypeEtablissementCmd;
import ml.kalanblowso.organization.application.command.CreerTypeStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.CreerTypeUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.CreerStatutJuridiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierTypeEtablissementCmd;
import ml.kalanblowso.organization.application.command.ModifierTypeStructureAdministrativeCmd;
import ml.kalanblowso.organization.domain.dto.ReferentielDto;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ReferentielAdapterTest {

    private final ReferentielUseCase referentielUseCase = mock(ReferentielUseCase.class);
    private final ReferentielAdapter adapter = new ReferentielAdapter(referentielUseCase);

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void creerTypeEtablissementShouldReturn201AndId() {
        CreerTypeEtablissementCmd cmd = new CreerTypeEtablissementCmd(
                "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(referentielUseCase.creerTypeEtablissement(any(CreerTypeEtablissementCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/referentiels/types-etablissement")));
        try {
            ResponseEntity<Id> response = adapter.creerTypeEtablissement(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/referentiels/types-etablissement/" + ID_1));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void creerTypeStructureAdministrativeShouldReturn201AndId() {
        CreerTypeStructureAdministrativeCmd cmd = new CreerTypeStructureAdministrativeCmd(
                "DIR", "Direction", "Direction régionale",
                StatutReference.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(referentielUseCase.creerTypeStructureAdministrative(any(CreerTypeStructureAdministrativeCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/referentiels/types-structure-administrative")));
        try {
            ResponseEntity<Id> response = adapter.creerTypeStructureAdministrative(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/referentiels/types-structure-administrative/" + ID_1));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void creerTypeUniteGeographiqueShouldReturn201AndId() {
        CreerTypeUniteGeographiqueCmd cmd = new CreerTypeUniteGeographiqueCmd(
                "RUE", "Rue", "Rue principale",
                StatutReference.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(referentielUseCase.creerTypeUniteGeographique(any(CreerTypeUniteGeographiqueCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/referentiels/types-unite-geographique")));
        try {
            ResponseEntity<Id> response = adapter.creerTypeUniteGeographique(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/referentiels/types-unite-geographique/" + ID_1));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void creerStatutJuridiqueShouldReturn201AndId() {
        CreerStatutJuridiqueCmd cmd = new CreerStatutJuridiqueCmd(
                "SARL", "SARL", "Société à responsabilité limitée",
                StatutReference.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(referentielUseCase.creerStatutJuridique(any(CreerStatutJuridiqueCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/referentiels/statuts-juridiques")));
        try {
            ResponseEntity<Id> response = adapter.creerStatutJuridique(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/referentiels/statuts-juridiques/" + ID_1));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void modifierTypeEtablissementShouldReturn204() {
        ModifierTypeEtablissementCmd cmd = new ModifierTypeEtablissementCmd(
                new Id(ID_1), "ECOLE2", "Ecole 2", "Ecole 2 primaire",
                StatutReference.INACTIVE,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        ResponseEntity<Void> response = adapter.modifierTypeEtablissement(new Id(ID_1), cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(referentielUseCase).modifierTypeEtablissement(any(ModifierTypeEtablissementCmd.class));
    }

    @Test
    void getByIdShouldReturn200AndDto() {
        ReferentielDto dto = new ReferentielDto(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );
        when(referentielUseCase.getReferentielParId(new Id(ID_1))).thenReturn(dto);

        ResponseEntity<ReferentielDto> response = adapter.getById("types-etablissement", new Id(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(Objects.requireNonNull(response.getBody()).code()).isEqualTo("ECOLE");
        assertThat(response.getBody().libelle()).isEqualTo("Ecole");
    }

    @Test
    void getByCodeShouldReturn200AndDto() {
        ReferentielDto dto = new ReferentielDto(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );
        when(referentielUseCase.getReferentielParCode("ECOLE", "types-etablissement")).thenReturn(dto);

        ResponseEntity<ReferentielDto> response = adapter.getByCode("types-etablissement", "ECOLE");

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(Objects.requireNonNull(response.getBody()).code()).isEqualTo("ECOLE");
    }

    @Test
    void listerShouldReturn200AndList() {
        ReferentielDto dto = new ReferentielDto(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );
        when(referentielUseCase.listerReferentiels("types-etablissement", PageRequest.of(0, 20))).thenReturn(PageResult.of(List.of(dto), 1, 0, 20));

        ResponseEntity<PageResult<ReferentielDto>> response = adapter.lister("types-etablissement", 0, 20);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(Objects.requireNonNull(response.getBody()).getContent()).hasSize(1);
        assertThat(response.getBody().getContent().getFirst().code()).isEqualTo("ECOLE");
    }

    @Test
    void listerActifsShouldReturn200AndList() {
        ReferentielDto dto = new ReferentielDto(
                new Id(ID_1), "ECOLE", "Ecole", "Ecole primaire",
                StatutReference.ACTIVE
        );
        when(referentielUseCase.listerReferentielsActifs("types-etablissement", PageRequest.of(0, 20))).thenReturn(PageResult.of(List.of(dto), 1, 0, 20));

        ResponseEntity<PageResult<ReferentielDto>> response = adapter.listerActifs("types-etablissement", 0, 20);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(Objects.requireNonNull(response.getBody()).getContent()).hasSize(1);
        assertThat(response.getBody().getContent().getFirst().statut()).isEqualTo(StatutReference.ACTIVE);
    }

    @Test
    void activerDesactiverShouldCallUseCase() {
        adapter.activerDesactiver("types-etablissement", new Id(ID_1), false);

        verify(referentielUseCase).activerDesactiverReferentiel(any());
    }

    @Test
    void modifierTypeStructureAdministrativeShouldReturn204() {
        ModifierTypeStructureAdministrativeCmd cmd = new ModifierTypeStructureAdministrativeCmd(
                new Id(ID_1), "DIR-REG", "Direction Regionale", "Direction régionale",
                StatutReference.INACTIVE,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        ResponseEntity<Void> response = adapter.modifierTypeStructureAdministrative(new Id(ID_1), cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(referentielUseCase).modifierTypeStructureAdministrative(any(ModifierTypeStructureAdministrativeCmd.class));
    }
}
