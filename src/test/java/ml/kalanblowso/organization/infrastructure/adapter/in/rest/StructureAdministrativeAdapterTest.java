package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import ml.kalanblowso.organization.application.usecases.StructureAdministrativeUseCase;
import ml.kalanblowso.organization.application.command.CreerStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ModifierStructureAdministrativeCmd;
import ml.kalanblowso.organization.application.command.ChangerStatutStructureAdministrativeCmd;
import ml.kalanblowso.organization.domain.dto.StructureAdministrativeDto;
import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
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

class StructureAdministrativeAdapterTest {

    private final StructureAdministrativeUseCase structureAdministrativeUseCase = mock(StructureAdministrativeUseCase.class);
    private final StructureAdministrativeAdapter adapter = new StructureAdministrativeAdapter(structureAdministrativeUseCase);

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID TYPE_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");

    @Test
    void creerShouldReturn201AndId() {
        CreerStructureAdministrativeCmd cmd = new CreerStructureAdministrativeCmd(
                "DIR-REG", "Direction Regionale", new Id(TYPE_ID),
                StatutStructureAdministrative.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(structureAdministrativeUseCase.creerStructureAdministrative(any(CreerStructureAdministrativeCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/structures-administratives")));
        try {
            ResponseEntity<Id> response = adapter.creer(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/structures-administratives/" + ID_1));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void modifierShouldReturn204() {
        ModifierStructureAdministrativeCmd cmd = new ModifierStructureAdministrativeCmd(
                new Id(ID_1), "DIR-REG2", "Direction Regionale 2",
                new Id(TYPE_ID), StatutStructureAdministrative.INACTIVE,
                UUID.randomUUID(), "modification", "UPDATE"
        );

        ResponseEntity<Void> response = adapter.modifier(new Id(ID_1), cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(structureAdministrativeUseCase).modifierStructureAdministrative(any(ModifierStructureAdministrativeCmd.class));
    }

    @Test
    void supprimerShouldReturn204() {
        ResponseEntity<Void> response = adapter.supprimer(new Id(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(structureAdministrativeUseCase).supprimerStructureAdministrative(new Id(ID_1));
    }

    @Test
    void changerStatutShouldReturn204() {
        ChangerStatutStructureAdministrativeCmd cmd = new ChangerStatutStructureAdministrativeCmd(
                new Id(ID_1), StatutStructureAdministrative.INACTIVE,
                UUID.randomUUID(), "desactivation", "UPDATE_STATUS"
        );

        ResponseEntity<Void> response = adapter.changerStatut(new Id(ID_1), cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(structureAdministrativeUseCase).changerStatutStructureAdministrative(any(ChangerStatutStructureAdministrativeCmd.class));
    }

    @Test
    void getByIdShouldReturn200AndDto() {
        StructureAdministrativeDto dto = new StructureAdministrativeDto(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );
        when(structureAdministrativeUseCase.getStructureAdministrativeParId(new Id(ID_1))).thenReturn(dto);

        ResponseEntity<StructureAdministrativeDto> response = adapter.getById(new Id(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(Objects.requireNonNull(response.getBody()).code()).isEqualTo("DIR-REG");
        assertThat(response.getBody().nom()).isEqualTo("Direction Regionale");
    }

    @Test
    void listerShouldReturn200AndList() {
        StructureAdministrativeDto dto = new StructureAdministrativeDto(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );
        when(structureAdministrativeUseCase.listerStructuresAdministratives(PageRequest.of(0, 20))).thenReturn(PageResult.of(List.of(dto), 1, 0, 20));

        ResponseEntity<PageResult<StructureAdministrativeDto>> response = adapter.lister(0, 20);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(Objects.requireNonNull(response.getBody()).getContent()).hasSize(1);
        assertThat(response.getBody().getContent().getFirst().code()).isEqualTo("DIR-REG");
    }

    @Test
    void listerParStatutShouldReturn200AndList() {
        StructureAdministrativeDto dto = new StructureAdministrativeDto(
                new Id(ID_1), "DIR-REG", "Direction Regionale",
                new Id(TYPE_ID), StatutStructureAdministrative.ACTIVE
        );
        when(structureAdministrativeUseCase.listerStructuresAdministrativesParStatut("ACTIVE")).thenReturn(List.of(dto));

        ResponseEntity<List<StructureAdministrativeDto>> response = adapter.listerParStatut("ACTIVE");

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().getFirst().statut()).isEqualTo(StatutStructureAdministrative.ACTIVE);
    }
}
