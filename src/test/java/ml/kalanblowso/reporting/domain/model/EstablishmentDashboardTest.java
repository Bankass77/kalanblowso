package ml.kalanblowso.reporting.domain.model;

import ml.kalanblowso.reporting.domain.vo.ReportId;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EstablishmentDashboardTest {

    @Test
    void shouldRespectEstablishmentPerimeter() {
        ReportId id = new ReportId(UUID.randomUUID());
        EstablishmentDashboard dashboardA = new EstablishmentDashboard(
                id, "ETAB-A", Map.of("nbEleves", 120.0));

        assertThat(dashboardA.establishmentId()).isEqualTo("ETAB-A");
        assertThat(dashboardA.id()).isEqualTo(id);
        assertThat(dashboardA.indicators()).containsEntry("nbEleves", 120.0);
        // Un dashboard d'un autre etablissement ne presente pas le meme perimetre
        EstablishmentDashboard dashboardB = new EstablishmentDashboard(
                id, "ETAB-B", Map.of("nbEleves", 120.0));
        assertThat(dashboardA.establishmentId()).isNotEqualTo(dashboardB.establishmentId());
    }

    @Test
    void shouldRejectNullEstablishment() {
        assertThatThrownBy(() -> new EstablishmentDashboard(
                new ReportId(UUID.randomUUID()), null, Map.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldRejectNullIndicators() {
        assertThatThrownBy(() -> new EstablishmentDashboard(
                new ReportId(UUID.randomUUID()), "ETAB-A", null))
                .isInstanceOf(NullPointerException.class);
    }
}
