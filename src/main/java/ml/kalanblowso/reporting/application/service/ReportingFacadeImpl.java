package ml.kalanblowso.reporting.application.service;

import ml.kalanblowso.reporting.api.DashboardView;
import ml.kalanblowso.reporting.api.ReportingFacade;
import ml.kalanblowso.reporting.application.port.output.ReportReadModelRepository;
import ml.kalanblowso.reporting.domain.model.DashboardKind;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ReportingFacadeImpl implements ReportingFacade {

    private final ReportReadModelRepository reportReadModelRepository;

    public ReportingFacadeImpl(ReportReadModelRepository reportReadModelRepository) {
        this.reportReadModelRepository = reportReadModelRepository;
    }

    @Override
    public Optional<DashboardView> findDashboard(String establishmentId) {
        return reportReadModelRepository.findEstablishmentDashboard(establishmentId)
                .map(d -> new DashboardView(d.id(), DashboardKind.ESTABLISHMENT, d.establishmentId(), d.indicators()));
    }

    @Override
    public Optional<DashboardView> findGroupDashboard(String groupId) {
        return reportReadModelRepository.findGroupDashboard(groupId)
                .map(d -> new DashboardView(d.id(), DashboardKind.GROUP, d.groupId(), d.indicators()));
    }

    @Override
    public Optional<DashboardView> findAuthorityDashboard(String authorityId) {
        return reportReadModelRepository.findAuthorityDashboard(authorityId)
                .map(d -> new DashboardView(d.id(), DashboardKind.AUTHORITY, d.authorityId(), d.indicators()));
    }
}
