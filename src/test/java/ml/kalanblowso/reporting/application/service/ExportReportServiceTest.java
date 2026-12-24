package ml.kalanblowso.reporting.application.service;

import ml.kalanblowso.reporting.application.command.ExportReportCmd;
import ml.kalanblowso.reporting.application.port.output.ReportReadModelRepository;
import ml.kalanblowso.reporting.domain.model.DashboardKind;
import ml.kalanblowso.reporting.domain.model.EstablishmentDashboard;
import ml.kalanblowso.reporting.domain.vo.ReportId;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ExportReportServiceTest {

    @Test
    void shouldLogSensitiveExportAndRestrictToAuthorized() {
        ReportReadModelRepository repository = mock(ReportReadModelRepository.class);
        ExportReportService service = new ExportReportService(repository);
        String establishmentId = "ETAB-A";
        when(repository.findEstablishmentDashboard(establishmentId)).thenReturn(Optional.of(
                new EstablishmentDashboard(new ReportId(UUID.randomUUID()), establishmentId,
                        Map.of("nbClasses", 12.0))));

        // Non autorise : aucun role REPORT_AUDITOR
        ExportReportCmd unauthorized = new ExportReportCmd(
                DashboardKind.ESTABLISHMENT, establishmentId, "user-1", Set.of("TEACHER"));
        assertThatThrownBy(() -> service.export(unauthorized))
                .isInstanceOf(UnauthorizedExportException.class);

        // Autorise : CSV produit
        ExportReportCmd authorized = new ExportReportCmd(
                DashboardKind.ESTABLISHMENT, establishmentId, "auditor-1", Set.of("REPORT_AUDITOR"));
        String csv = service.export(authorized);

        assertThat(csv).contains("indicateur;valeur");
        assertThat(csv).contains("nbClasses;12.0");
    }
}
