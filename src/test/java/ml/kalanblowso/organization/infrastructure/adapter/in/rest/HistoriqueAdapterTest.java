package ml.kalanblowso.organization.infrastructure.adapter.in.rest;

import ml.kalanblowso.organization.application.usecases.HistoriqueUseCase;
import ml.kalanblowso.organization.domain.vo.Id;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class HistoriqueAdapterTest {

    private final HistoriqueUseCase historiqueUseCase = mock(HistoriqueUseCase.class);
    private final HistoriqueAdapter adapter = new HistoriqueAdapter(historiqueUseCase);

    private static final UUID ID_1 = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test
    void getHistoriqueShouldReturn200() {
        when(historiqueUseCase.getHistorique(new Id(ID_1), "Etablissement"))
                .thenReturn("historique");

        ResponseEntity<Object> response = adapter.getHistorique("Etablissement", new Id(ID_1));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo("historique");
    }

    @Test
    void getVersionALaDateShouldReturn200() {
        when(historiqueUseCase.getVersionALaDate(eq(new Id(ID_1)), eq("Etablissement"), any(LocalDate.class)))
                .thenReturn("version");

        ResponseEntity<Object> response = adapter.getVersionALaDate("Etablissement", new Id(ID_1), LocalDate.of(2026, 1, 15));

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo("version");
    }
}
