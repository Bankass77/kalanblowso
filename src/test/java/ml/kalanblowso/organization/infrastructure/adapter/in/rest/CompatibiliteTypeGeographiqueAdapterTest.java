package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import ml.kalanblowso.organization.application.usecases.CompatibiliteTypeGeographiqueUseCase;
import ml.kalanblowso.organization.application.command.CreerCompatibiliteTypeGeographiqueCmd;
import ml.kalanblowso.organization.domain.model.StatutReference;
import ml.kalanblowso.organization.domain.vo.Id;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;
import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class CompatibiliteTypeGeographiqueAdapterTest {

    private final CompatibiliteTypeGeographiqueUseCase compatibiliteTypeGeographiqueUseCase = mock(CompatibiliteTypeGeographiqueUseCase.class);
    private final CompatibiliteTypeGeographiqueAdapter adapter = new CompatibiliteTypeGeographiqueAdapter(compatibiliteTypeGeographiqueUseCase);

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID PARENT_ID = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final UUID ENFANT_ID = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

    @Test
    void creerShouldReturn201AndId() {
        CreerCompatibiliteTypeGeographiqueCmd cmd = new CreerCompatibiliteTypeGeographiqueCmd(
                new Id(PARENT_ID), new Id(ENFANT_ID),
                StatutReference.ACTIVE,
                UUID.randomUUID(), "creation", "CREATE"
        );
        when(compatibiliteTypeGeographiqueUseCase.creerCompatibilite(any(CreerCompatibiliteTypeGeographiqueCmd.class)))
                .thenReturn(new Id(ID_1));

        ResponseEntity<Id> response = adapter.creer(cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(new Id(ID_1));
        assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("/api/compatibilites-types-geographiques/" + ID_1));
    }

    @Test
    void supprimerShouldReturn204() {
        ResponseEntity<Void> response = adapter.supprimer(new Id(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(compatibiliteTypeGeographiqueUseCase).supprimerCompatibilite(any());
    }

    @Test
    void estCompatibleShouldReturn200AndBoolean() {
        when(compatibiliteTypeGeographiqueUseCase.estCompatible(eq(new Id(PARENT_ID)), eq(new Id(ENFANT_ID))))
                .thenReturn(true);

        ResponseEntity<Boolean> response = adapter.estCompatible(new Id(PARENT_ID), new Id(ENFANT_ID));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isTrue();
    }

    @Test
    void listerTypesParentsShouldReturn200AndList() {
        when(compatibiliteTypeGeographiqueUseCase.listerTypesParents(eq(new Id(ENFANT_ID))))
                .thenReturn(List.of(new Id(PARENT_ID)));

        ResponseEntity<List<Id>> response = adapter.listerTypesParents(new Id(ENFANT_ID));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0)).isEqualTo(new Id(PARENT_ID));
    }

    @Test
    void listerTypesEnfantsShouldReturn200AndList() {
        when(compatibiliteTypeGeographiqueUseCase.listerTypesEnfants(eq(new Id(PARENT_ID))))
                .thenReturn(List.of(new Id(ENFANT_ID)));

        ResponseEntity<List<Id>> response = adapter.listerTypesEnfants(new Id(PARENT_ID));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).hasSize(1);
        assertThat(response.getBody().get(0)).isEqualTo(new Id(ENFANT_ID));
    }
}
