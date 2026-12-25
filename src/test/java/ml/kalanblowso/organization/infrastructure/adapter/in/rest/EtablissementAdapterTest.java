package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import ml.kalanblowso.organization.application.usecases.EtablissementUseCase;
import ml.kalanblowso.organization.application.command.CreerEtablissementCmd;
import ml.kalanblowso.organization.application.command.ModifierEtablissementCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutEtablissementCmd;
import ml.kalanblowso.organization.domain.dto.EtablissementDto;
import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import ml.kalanblowso.organization.domain.vo.Id;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import ml.kalanblowso.organization.domain.vo.PageRequest;
import ml.kalanblowso.organization.domain.vo.PageResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EtablissementAdapterTest {

    private final EtablissementUseCase etablissementUseCase = mock(EtablissementUseCase.class);
    private final EtablissementAdapter adapter = new EtablissementAdapter(etablissementUseCase);

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID TYPE_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID STATUT_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

    @Test
    void creerShouldReturn201AndId() {
        CreerEtablissementCmd cmd = new CreerEtablissementCmd(
                "ETB-001", "Ecole Jules Ferry", "Jules Ferry",
                "15 rue de la Paix", 48.8566, 2.3522,
                new Id(TYPE_ID), new Id(STATUT_ID),
                StatutEtablissement.ACTIF,
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(etablissementUseCase.creerEtablissement(any(CreerEtablissementCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/etablissements")));
        try {
            ResponseEntity<Id> response = adapter.creer(cmd);

            assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/etablissements/" + ID_1));
            verify(etablissementUseCase).creerEtablissement(any(CreerEtablissementCmd.class));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void modifierShouldReturn204() {
        ModifierEtablissementCmd cmd = new ModifierEtablissementCmd(
                new Id(ID_1), "ETB-002", "Nouveau Nom", "Nouveau",
                "Nouvelle adresse", 48.8566, 2.3522,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.SUSPENDU,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        ResponseEntity<Void> response = adapter.modifier(new Id(ID_1), cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(etablissementUseCase).modifierEtablissement(any(ModifierEtablissementCmd.class));
    }

    @Test
    void supprimerShouldReturn204() {
        ResponseEntity<Void> response = adapter.supprimer(new Id(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(etablissementUseCase).supprimerEtablissement(new Id(ID_1));
    }

    @Test
    void changerStatutShouldReturn204() {
        ChangerStatutEtablissementCmd cmd = new ChangerStatutEtablissementCmd(
                new Id(ID_1), StatutEtablissement.FERME,
                UUID.randomUUID(), "fermeture", "UPDATE_STATUS"
        );

        ResponseEntity<Void> response = adapter.changerStatut(new Id(ID_1), cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(etablissementUseCase).changerStatutEtablissement(any(ChangerStatutEtablissementCmd.class));
    }

    @Test
    void getByIdShouldReturn200AndDto() {
        EtablissementDto dto = new EtablissementDto(
                new Id(ID_1), "ETB-001", "Ecole Jules Ferry", "Jules Ferry",
                "15 rue de la Paix", 48.8566, 2.3522,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );
        when(etablissementUseCase.getEtablissementParId(new Id(ID_1))).thenReturn(dto);

        ResponseEntity<EtablissementDto> response = adapter.getById(new Id(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().code()).isEqualTo("ETB-001");
        assertThat(response.getBody().nomOfficiel()).isEqualTo("Ecole Jules Ferry");
    }

    @Test
    void getByCodeShouldReturn200AndDto() {
        EtablissementDto dto = new EtablissementDto(
                new Id(ID_1), "ETB-001", "Ecole Jules Ferry", "Jules Ferry",
                "15 rue de la Paix", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );
        when(etablissementUseCase.getEtablissementParCode("ETB-001")).thenReturn(dto);

        ResponseEntity<EtablissementDto> response = adapter.getByCode("ETB-001");

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().code()).isEqualTo("ETB-001");
    }

    @Test
    void listerShouldReturn200AndList() {
        EtablissementDto dto = new EtablissementDto(
                new Id(ID_1), "ETB-001", "Ecole Jules Ferry", "Jules Ferry",
                "15 rue de la Paix", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );
        when(etablissementUseCase.listerEtablissements(PageRequest.of(0, 20))).thenReturn(PageResult.of(List.of(dto), 1, 0, 20));

        ResponseEntity<PageResult<EtablissementDto>> response = adapter.lister(0, 20);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().getContent()).hasSize(1);
        assertThat(response.getBody().getContent().get(0).code()).isEqualTo("ETB-001");
    }

    @Test
    void listerParStatutShouldReturn200AndList() {
        EtablissementDto dto = new EtablissementDto(
                new Id(ID_1), "ETB-001", "Ecole Jules Ferry", "Jules Ferry",
                "15 rue de la Paix", null, null,
                new Id(TYPE_ID), new Id(STATUT_ID), StatutEtablissement.ACTIF
        );
        when(etablissementUseCase.listerEtablissementsParStatut("ACTIF")).thenReturn(List.of(dto));

        ResponseEntity<List<EtablissementDto>> response = adapter.listerParStatut("ACTIF");

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).statut()).isEqualTo(StatutEtablissement.ACTIF);
    }
}
