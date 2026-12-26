package ml.kalanblowso.reporting.application.service;

import ml.kalanblowso.academicstructure.api.AcademicStructureFacade;
import ml.kalanblowso.reporting.application.command.GenerateDashboardCmd;
import ml.kalanblowso.reporting.application.port.in.GenerateDashboardUseCase;
import ml.kalanblowso.reporting.application.port.output.ReportReadModelRepository;
import ml.kalanblowso.reporting.domain.model.EstablishmentDashboard;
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
                UUID schoolYearId;
                try {
                    schoolYearId = UUID.fromString(cmd.anneeScolaire());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("identifiant annee scolaire invalide: " + cmd.anneeScolaire(), e);
                }
                double nbClasses = academicStructureFacade
                        .findClassesByEtablissement(establishmentId, schoolYearId).size();
                reportReadModelRepository.saveEstablishmentDashboard(new EstablishmentDashboard(
                        id, cmd.scopeId(), Map.of("nbClasses", nbClasses)));
            }
            case GROUP, AUTHORITY -> throw new UnsupportedOperationException(
                    "generation " + cmd.kind() + " non disponible : aucune API d'agregation groupe/autorite n'existe encore");
        }
        return id;
    }
}
