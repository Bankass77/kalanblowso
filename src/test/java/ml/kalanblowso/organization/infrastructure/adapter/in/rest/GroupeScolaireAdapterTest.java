package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import ml.kalanblowso.organization.application.usecases.GroupeScolaireUseCase;
import ml.kalanblowso.organization.application.command.CreerGroupeScolaireCmd;
import ml.kalanblowso.organization.application.command.ModifierGroupeScolaireCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutGroupeScolaireCmd;
import ml.kalanblowso.organization.domain.dto.GroupeScolaireDto;
import ml.kalanblowso.organization.domain.model.StatutGroupeScolaire;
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

class GroupeScolaireAdapterTest {

    private final GroupeScolaireUseCase groupeScolaireUseCase = mock(GroupeScolaireUseCase.class);
    private final GroupeScolaireAdapter adapter = new GroupeScolaireAdapter(groupeScolaireUseCase);

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void creerShouldReturn201AndId() {
        CreerGroupeScolaireCmd cmd = new CreerGroupeScolaireCmd(
                "GS-001", "Groupe Scolaire Centre", "Centre",
                StatutGroupeScolaire.ACTIF,
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(groupeScolaireUseCase.creerGroupeScolaire(any(CreerGroupeScolaireCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/groupes-scolaires")));
        try {
            ResponseEntity<Id> response = adapter.creer(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/groupes-scolaires/" + ID_1));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void modifierShouldReturn204() {
        ModifierGroupeScolaireCmd cmd = new ModifierGroupeScolaireCmd(
                new Id(ID_1), "GS-002", "Nouveau Nom", "Nouveau",
                StatutGroupeScolaire.INACTIF,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        ResponseEntity<Void> response = adapter.modifier(new Id(ID_1), cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(groupeScolaireUseCase).modifierGroupeScolaire(any(ModifierGroupeScolaireCmd.class));
    }

    @Test
    void supprimerShouldReturn204() {
        ResponseEntity<Void> response = adapter.supprimer(new Id(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(groupeScolaireUseCase).supprimerGroupeScolaire(new Id(ID_1));
    }

    @Test
    void changerStatutShouldReturn204() {
        ChangerStatutGroupeScolaireCmd cmd = new ChangerStatutGroupeScolaireCmd(
                new Id(ID_1), StatutGroupeScolaire.INACTIF,
                UUID.randomUUID(), "desactivation", "UPDATE_STATUS"
        );

        ResponseEntity<Void> response = adapter.changerStatut(new Id(ID_1), cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(groupeScolaireUseCase).changerStatutGroupeScolaire(any(ChangerStatutGroupeScolaireCmd.class));
    }

    @Test
    void getByIdShouldReturn200AndDto() {
        GroupeScolaireDto dto = new GroupeScolaireDto(
                new Id(ID_1), "GS-001", "Groupe Scolaire Centre", "Centre",
                StatutGroupeScolaire.ACTIF
        );
        when(groupeScolaireUseCase.getGroupeScolaireParId(new Id(ID_1))).thenReturn(dto);

        ResponseEntity<GroupeScolaireDto> response = adapter.getById(new Id(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().code()).isEqualTo("GS-001");
        assertThat(response.getBody().nomOfficiel()).isEqualTo("Groupe Scolaire Centre");
    }

    @Test
    void listerShouldReturn200AndList() {
        GroupeScolaireDto dto = new GroupeScolaireDto(
                new Id(ID_1), "GS-001", "Groupe Scolaire Centre", "Centre",
                StatutGroupeScolaire.ACTIF
        );
        when(groupeScolaireUseCase.listerGroupesScolaires(PageRequest.of(0, 20))).thenReturn(PageResult.of(List.of(dto), 1, 0, 20));

        ResponseEntity<PageResult<GroupeScolaireDto>> response = adapter.lister(0, 20);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody().getContent()).hasSize(1);
        assertThat(response.getBody().getContent().get(0).code()).isEqualTo("GS-001");
    }

    @Test
    void listerParStatutShouldReturn200AndList() {
        GroupeScolaireDto dto = new GroupeScolaireDto(
                new Id(ID_1), "GS-001", "Groupe Scolaire Centre", "Centre",
                StatutGroupeScolaire.ACTIF
        );
        when(groupeScolaireUseCase.listerGroupesScolairesParStatut("ACTIF")).thenReturn(List.of(dto));

        ResponseEntity<List<GroupeScolaireDto>> response = adapter.listerParStatut("ACTIF");

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).statut()).isEqualTo(StatutGroupeScolaire.ACTIF);
    }
}
