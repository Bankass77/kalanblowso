package ml.kalanblowso.reporting.application.service;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.academicstructure.api.SchoolClassView;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;
import ml.kalanblowso.reporting.application.command.GenerateDashboardCmd;
import ml.kalanblowso.reporting.application.port.output.ReportReadModelRepository;
import ml.kalanblowso.reporting.domain.model.DashboardKind;
import ml.kalanblowso.reporting.domain.model.EstablishmentDashboard;
import ml.kalanblowso.reporting.domain.vo.ReportId;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GenerateDashboardServiceTest {

    @Test
    void shouldGenerateEstablishmentDashboardWithClassCount() {
        AcademicStructureFacade academicStructureFacade = mock(AcademicStructureFacade.class);
        ReportReadModelRepository repository = mock(ReportReadModelRepository.class);
        GenerateDashboardService service = new GenerateDashboardService(academicStructureFacade, repository);
        UUID establishmentId = UUID.randomUUID();
        UUID schoolYearId = UUID.fromString("11111111-1111-1111-1111-111111111002");
        when(academicStructureFacade.findClassesByEtablissement(establishmentId, schoolYearId))
                .thenReturn(List.of(
                        new SchoolClassView(new SchoolClassId(UUID.randomUUID()), establishmentId, "6e A", 1, true, schoolYearId),
                        new SchoolClassView(new SchoolClassId(UUID.randomUUID()), establishmentId, "5e B", 2, true, schoolYearId)));

        ReportId id = service.generate(new GenerateDashboardCmd(
                DashboardKind.ESTABLISHMENT, establishmentId.toString(), schoolYearId.toString()));

        assertThat(id).isNotNull();
        ArgumentCaptor<EstablishmentDashboard> captor = ArgumentCaptor.forClass(EstablishmentDashboard.class);
        verify(repository).saveEstablishmentDashboard(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(id);
        assertThat(captor.getValue().establishmentId()).isEqualTo(establishmentId.toString());
        assertThat(captor.getValue().indicators()).containsEntry("nbClasses", 2.0);
    }

    @Test
    void shouldRejectGroupGenerationUntilAggregationApiExists() {
        AcademicStructureFacade academicStructureFacade = mock(AcademicStructureFacade.class);
        ReportReadModelRepository repository = mock(ReportReadModelRepository.class);
        GenerateDashboardService service = new GenerateDashboardService(academicStructureFacade, repository);

        // Aucune API d'agregation groupe n'existe : echec explicite, pas de dashboard vide fabrique
        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                service.generate(new GenerateDashboardCmd(DashboardKind.GROUP, "GROUPE-1", null)))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
