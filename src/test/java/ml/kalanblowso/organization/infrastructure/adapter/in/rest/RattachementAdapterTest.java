package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import ml.kalanblowso.organization.application.usecases.RattachementUseCase;
import ml.kalanblowso.organization.application.command.CreerRattachementAdministratifCmd;
import ml.kalanblowso.organization.application.command.CreerRattachementGroupeCmd;
import ml.kalanblowso.organization.application.command.CreerRattachementGeographiqueEtablissementCmd;
import ml.kalanblowso.organization.application.command.CreerRelationHierarchiqueGeographiqueCmd;
import ml.kalanblowso.organization.application.command.CreerRattachementAdministratifGroupeCmd;
import ml.kalanblowso.organization.domain.dto.RattachementAdministratifDto;
import ml.kalanblowso.organization.domain.vo.Id;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class RattachementAdapterTest {

    private final RattachementUseCase rattachementUseCase = mock(RattachementUseCase.class);
    private final RattachementAdapter adapter = new RattachementAdapter(rattachementUseCase, "/{id}");

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID ETABLISSEMENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID STRUCTURE_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
    private static final UUID GROUPE_ID = UUID.fromString("cccccccc-cccc-cccc-cccc-cccccccccccc");

    @Test
    void creerRattachementAdministratifShouldReturn201AndId() {
        CreerRattachementAdministratifCmd cmd = new CreerRattachementAdministratifCmd(
                new Id(ETABLISSEMENT_ID), new Id(STRUCTURE_ID),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(rattachementUseCase.creerRattachementAdministratif(any(CreerRattachementAdministratifCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/rattachements/administratifs")));
        try {
            ResponseEntity<Id> response = adapter.creerRattachementAdministratif(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/rattachements/administratifs/" + ID_1));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void creerRattachementGroupeShouldReturn201AndId() {
        CreerRattachementGroupeCmd cmd = new CreerRattachementGroupeCmd(
                new Id(ETABLISSEMENT_ID), new Id(GROUPE_ID),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(rattachementUseCase.creerRattachementGroupe(any(CreerRattachementGroupeCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/rattachements/groupes")));
        try {
            ResponseEntity<Id> response = adapter.creerRattachementGroupe(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/rattachements/groupes/" + ID_1));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void creerRattachementGeographiqueShouldReturn201AndId() {
        CreerRattachementGeographiqueEtablissementCmd cmd = new CreerRattachementGeographiqueEtablissementCmd(
                new Id(ETABLISSEMENT_ID), new Id(STRUCTURE_ID),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(rattachementUseCase.creerRattachementGeographiqueEtablissement(any(CreerRattachementGeographiqueEtablissementCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/rattachements/geographiques")));
        try {
            ResponseEntity<Id> response = adapter.creerRattachementGeographique(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/rattachements/geographiques/" + ID_1));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void creerRelationHierarchiqueShouldReturn201AndId() {
        CreerRelationHierarchiqueGeographiqueCmd cmd = new CreerRelationHierarchiqueGeographiqueCmd(
                new Id(ETABLISSEMENT_ID), new Id(STRUCTURE_ID),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(rattachementUseCase.creerRelationHierarchiqueGeographique(any(CreerRelationHierarchiqueGeographiqueCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/rattachements/relations-hierarchiques")));
        try {
            ResponseEntity<Id> response = adapter.creerRelationHierarchique(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/rattachements/relations-hierarchiques/" + ID_1));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void creerRattachementAdministratifGroupeShouldReturn201AndId() {
        CreerRattachementAdministratifGroupeCmd cmd = new CreerRattachementAdministratifGroupeCmd(
                new Id(GROUPE_ID), new Id(STRUCTURE_ID),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31),
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(rattachementUseCase.creerRattachementAdministratifGroupe(any(CreerRattachementAdministratifGroupeCmd.class)))
                .thenReturn(new Id(ID_1));

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(
                new MockHttpServletRequest("POST", "/api/1/rattachements/administratifs-groupes")));
        try {
            ResponseEntity<Id> response = adapter.creerRattachementAdministratifGroupe(cmd);

            assertThat(response.getStatusCode().value()).isEqualTo(201);
            assertThat(response.getBody()).isEqualTo(new Id(ID_1));
            assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("http://localhost/api/1/rattachements/administratifs-groupes/" + ID_1));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    @Test
    void listerRattachementsAdministratifsParEtablissementShouldReturn200() {
        RattachementAdministratifDto dto = new RattachementAdministratifDto(
                new Id(ID_1), new Id(ETABLISSEMENT_ID), new Id(STRUCTURE_ID),
                LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)
        );
        when(rattachementUseCase.listerRattachementsAdministratifsParEtablissement(new Id(ETABLISSEMENT_ID)))
                .thenReturn(List.of(dto));

        ResponseEntity<List<RattachementAdministratifDto>> response = adapter.listerParEtablissement(new Id(ETABLISSEMENT_ID));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0).id()).isEqualTo(new Id(ID_1));
    }

    @Test
    void supprimerShouldReturn204() {
        ResponseEntity<Void> response = adapter.supprimer(new Id(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(rattachementUseCase).supprimerRattachement(any());
    }
}
