package ml.kalanblowso.reporting.adapter.in.web;

import ml.kalanblowso.reporting.api.DashboardView;
import ml.kalanblowso.reporting.api.ReportingFacade;
import ml.kalanblowso.reporting.application.command.ExportReportCmd;
import ml.kalanblowso.reporting.application.command.GenerateDashboardCmd;
import ml.kalanblowso.reporting.application.port.in.ExportReportUseCase;
import ml.kalanblowso.reporting.application.port.in.GenerateDashboardUseCase;
import ml.kalanblowso.reporting.application.service.UnauthorizedExportException;
import ml.kalanblowso.reporting.domain.model.DashboardKind;
import ml.kalanblowso.reporting.domain.vo.ReportId;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReportingControllerTest {

    private final ReportingFacade facade = mock(ReportingFacade.class);
    private final GenerateDashboardUseCase generateUseCase = mock(GenerateDashboardUseCase.class);
    private final ExportReportUseCase exportUseCase = mock(ExportReportUseCase.class);
    private final ReportingController controller = new ReportingController(facade, generateUseCase, exportUseCase);

    @Test
    void shouldShowGroupConsolidatedDashboard() {
        when(facade.findGroupDashboard("GROUPE-1")).thenReturn(Optional.of(new DashboardView(
                new ReportId(UUID.randomUUID()), DashboardKind.GROUP, "GROUPE-1",
                Map.of("nbClasses", 42.0))));

        ResponseEntity<?> response = controller.getGroupDashboard("GROUPE-1");

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturn404ForUnknownEstablishmentDashboard() {
        when(facade.findDashboard("INCONNU")).thenReturn(Optional.empty());

        ResponseEntity<?> response = controller.getEstablishmentDashboard("INCONNU");

        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void shouldGenerateDashboardAndReturn201() {
        ReportId id = new ReportId(UUID.randomUUID());
        when(generateUseCase.generate(any(GenerateDashboardCmd.class))).thenReturn(id);

        ResponseEntity<ReportId> response = controller.generate(
                new GenerateDashboardCmd(DashboardKind.ESTABLISHMENT, "ETAB-A", "2025-2026"));

        assertThat(response.getStatusCode().value()).isEqualTo(201);
        assertThat(response.getBody()).isEqualTo(id);
    }

    @Test
    void shouldMapUnauthorizedExportTo403() {
        ExportReportCmd cmd = new ExportReportCmd(DashboardKind.ESTABLISHMENT, "ETAB-A");
        when(exportUseCase.export(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anySet()))
                .thenThrow(new UnauthorizedExportException("refuse"));

        ResponseEntity<String> response = controller.export(cmd);

        assertThat(response.getStatusCode().value()).isEqualTo(403);
    }

    @Test
    void shouldMapUnsupportedGenerationTo501() {
        when(generateUseCase.generate(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new UnsupportedOperationException("non disponible"));

        ResponseEntity<ReportId> response = controller.generate(
                new GenerateDashboardCmd(DashboardKind.GROUP, "GROUPE-1", null));

        assertThat(response.getStatusCode().value()).isEqualTo(501);
    }
}
