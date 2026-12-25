package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import ml.kalanblowso.organization.application.usecases.UniteGeographiqueUseCase;
import ml.kalanblowso.organization.application.command.CreerUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ModifierUniteGeographiqueCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutUniteGeographiqueCmd;
import ml.kalanblowso.organization.domain.dto.UniteGeographiqueDto;
import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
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

class UniteGeographiqueAdapterTest {

    private final UniteGeographiqueUseCase uniteGeographiqueUseCase = mock(UniteGeographiqueUseCase.class);
    private final UniteGeographiqueAdapter adapter = new UniteGeographiqueAdapter(uniteGeographiqueUseCase);

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID TYPE_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    @Test
    void creerShouldReturn201AndId() {
        CreerUniteGeographiqueCmd cmd = new CreerUniteGeographiqueCmd(
                "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(uniteGeographiqueUseCase.creerUniteGeographique(any(CreerUniteGeographiqueCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/unites-geographiques")));
        try {
            ResponseEntity<Id> response = adapter.creer(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/unites-geographiques/" + ID_1));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void modifierShouldReturn204() {
        ModifierUniteGeographiqueCmd cmd = new ModifierUniteGeographiqueCmd(
                new Id(ID_1), "ML", "Mali Nouveau", new Id(TYPE_ID),
                StatutUniteGeographique.INACTIVE,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        ResponseEntity<Void> response = adapter.modifier(new Id(ID_1), cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(uniteGeographiqueUseCase).modifierUniteGeographique(any(ModifierUniteGeographiqueCmd.class));
    }

    @Test
    void supprimerShouldReturn204() {
        ResponseEntity<Void> response = adapter.supprimer(new Id(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(uniteGeographiqueUseCase).supprimerUniteGeographique(new Id(ID_1));
    }

    @Test
    void changerStatutShouldReturn204() {
        ChangerStatutUniteGeographiqueCmd cmd = new ChangerStatutUniteGeographiqueCmd(
                new Id(ID_1), StatutUniteGeographique.INACTIVE,
                UUID.randomUUID(), "desactivation", "UPDATE_STATUS"
        );

        ResponseEntity<Void> response = adapter.changerStatut(new Id(ID_1), cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(uniteGeographiqueUseCase).changerStatutUniteGeographique(any(ChangerStatutUniteGeographiqueCmd.class));
    }

    @Test
    void getByIdShouldReturn200AndDto() {
        UniteGeographiqueDto dto = new UniteGeographiqueDto(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE
        );
        when(uniteGeographiqueUseCase.getUniteGeographiqueParId(new Id(ID_1))).thenReturn(dto);

        ResponseEntity<UniteGeographiqueDto> response = adapter.getById(new Id(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(Objects.requireNonNull(response.getBody()).code()).isEqualTo("ML");
        assertThat(response.getBody().nom()).isEqualTo("Mali");
    }

    @Test
    void listerShouldReturn200AndList() {
        UniteGeographiqueDto dto = new UniteGeographiqueDto(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE
        );
        when(uniteGeographiqueUseCase.listerUnitesGeographiques(PageRequest.of(0, 20))).thenReturn(PageResult.of(List.of(dto), 1, 0, 20));

        ResponseEntity<PageResult<UniteGeographiqueDto>> response = adapter.lister(0, 20);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(Objects.requireNonNull(response.getBody()).getContent()).hasSize(1);
        assertThat(response.getBody().getContent().getFirst().code()).isEqualTo("ML");
    }

    @Test
    void listerParTypeShouldReturn200AndList() {
        UniteGeographiqueDto dto = new UniteGeographiqueDto(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE
        );
        when(uniteGeographiqueUseCase.listerUnitesGeographiquesParType(new Id(TYPE_ID)))
                .thenReturn(List.of(dto));

        ResponseEntity<List<UniteGeographiqueDto>> response = adapter.listerParType(new Id(TYPE_ID));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().getFirst().code()).isEqualTo("ML");
    }

    @Test
    void listerParStatutShouldReturn200AndList() {
        UniteGeographiqueDto dto = new UniteGeographiqueDto(
                new Id(ID_1), "ML", "Mali", new Id(TYPE_ID),
                StatutUniteGeographique.ACTIVE
        );
        when(uniteGeographiqueUseCase.listerUnitesGeographiquesParStatut("ACTIVE")).thenReturn(List.of(dto));

        ResponseEntity<List<UniteGeographiqueDto>> response = adapter.listerParStatut("ACTIVE");

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().getFirst().statut()).isEqualTo(StatutUniteGeographique.ACTIVE);
    }
}
