package ml.kalanblowso.reporting.application.service;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.reporting.application.command.GenerateDashboardCmd;
import ml.kalanblowso.reporting.application.port.in.GenerateDashboardUseCase;
import ml.kalanblowso.reporting.application.port.output.ReportReadModelRepository;
import ml.kalanblowso.reporting.domain.model.AuthorityDashboard;
import ml.kalanblowso.reporting.domain.model.EstablishmentDashboard;
import ml.kalanblowso.reporting.domain.model.GroupDashboard;
import ml.kalanblowso.reporting.domain.vo.ReportId;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class GenerateDashboardService implements GenerateDashboardUseCase {

    private final AcademicStructureFacade academicStructureFacade;
    private final ReportReadModelRepository reportReadModelRepository;

    public GenerateDashboardService(AcademicStructureFacade academicStructureFacade,
                                    ReportReadModelRepository reportReadModelRepository) {
        this.academicStructureFacade = academicStructureFacade;
        this.reportReadModelRepository = reportReadModelRepository;
    }

    @Override
    public ReportId generate(GenerateDashboardCmd cmd) {
        ReportId id = new ReportId(UUID.randomUUID());
        switch (cmd.kind()) {
            case ESTABLISHMENT -> {
                if (cmd.anneeScolaire() == null || cmd.anneeScolaire().isBlank()) {
                    throw new IllegalArgumentException("anneeScolaire obligatoire pour un tableau de bord etablissement");
                }
                UUID establishmentId;
                try {
                    establishmentId = UUID.fromString(cmd.scopeId());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("identifiant etablissement invalide: " + cmd.scopeId(), e);
                }
                double nbClasses = academicStructureFacade
                        .findClassesByEtablissement(establishmentId, cmd.anneeScolaire()).size();
                reportReadModelRepository.saveEstablishmentDashboard(new EstablishmentDashboard(
                        id, cmd.scopeId(), Map.of("nbClasses", nbClasses)));
            }
            case GROUP -> reportReadModelRepository.saveGroupDashboard(
                    new GroupDashboard(id, cmd.scopeId(), Map.of()));
            case AUTHORITY -> reportReadModelRepository.saveAuthorityDashboard(
                    new AuthorityDashboard(id, cmd.scopeId(), Map.of()));
        }
        return id;
    }
}
