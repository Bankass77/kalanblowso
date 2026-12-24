package ml.kalanblowso.reporting.infrastructure.adapter.out.persistence;

import ml.kalanblowso.reporting.application.port.output.ReportReadModelRepository;
import ml.kalanblowso.reporting.domain.model.EstablishmentDashboard;
import ml.kalanblowso.reporting.domain.model.GroupDashboard;
import ml.kalanblowso.reporting.domain.vo.ReportId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test d'integration de la persistence des read models de reporting (H2).
 */
@SpringBootTest
@Transactional
class DashboardPersistenceIntegrationTest {

    @Autowired
    private ReportReadModelRepository repository;

    @Test
    void savePuisFindDoitRetournerLeMemeDashboardEtablissement() {
        ReportId id = new ReportId(UUID.randomUUID());
        repository.saveEstablishmentDashboard(new EstablishmentDashboard(
                id, "ETAB-A", Map.of("nbClasses", 12.0, "nbEleves", 340.0)));

        Optional<EstablishmentDashboard> retrouve = repository.findEstablishmentDashboard("ETAB-A");

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().id()).isEqualTo(id);
        assertThat(retrouve.get().indicators())
                .containsEntry("nbClasses", 12.0)
                .containsEntry("nbEleves", 340.0);
        // Perimetre : aucun dashboard pour un autre etablissement
        assertThat(repository.findEstablishmentDashboard("ETAB-B")).isEmpty();
    }

    @Test
    void savePuisFindDoitRetournerLeMemeDashboardGroupe() {
        ReportId id = new ReportId(UUID.randomUUID());
        repository.saveGroupDashboard(new GroupDashboard(id, "GROUPE-1", Map.of("nbClasses", 42.0)));

        Optional<GroupDashboard> retrouve = repository.findGroupDashboard("GROUPE-1");

        assertThat(retrouve).isPresent();
        assertThat(retrouve.get().id()).isEqualTo(id);
        assertThat(retrouve.get().indicators()).containsEntry("nbClasses", 42.0);
    }
}
