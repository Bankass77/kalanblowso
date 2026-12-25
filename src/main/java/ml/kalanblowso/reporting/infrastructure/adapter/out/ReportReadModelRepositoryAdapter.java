package ml.kalanblowso.reporting.infrastructure.adapter.out;

import ml.kalanblowso.reporting.application.port.output.ReportReadModelRepository;
import ml.kalanblowso.reporting.domain.model.AuthorityDashboard;
import ml.kalanblowso.reporting.domain.model.DashboardKind;
import ml.kalanblowso.reporting.domain.model.EstablishmentDashboard;
import ml.kalanblowso.reporting.domain.model.GroupDashboard;
import ml.kalanblowso.reporting.domain.vo.ReportId;
import ml.kalanblowso.reporting.infrastructure.adapter.out.persistence.jpa.entity.ReportReadModelJpaEntity;
import ml.kalanblowso.reporting.infrastructure.adapter.out.persistence.jpa.repository.ReportReadModelJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class ReportReadModelRepositoryAdapter implements ReportReadModelRepository {

    private final ReportReadModelJpaRepository reportReadModelJpaRepository;

    public ReportReadModelRepositoryAdapter(ReportReadModelJpaRepository reportReadModelJpaRepository) {
        this.reportReadModelJpaRepository = reportReadModelJpaRepository;
    }

    @Override
    public Optional<EstablishmentDashboard> findEstablishmentDashboard(String establishmentId) {
        List<ReportReadModelJpaEntity> rows = reportReadModelJpaRepository
                .findByKindAndScopeId(DashboardKind.ESTABLISHMENT.name(), establishmentId);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new EstablishmentDashboard(
                new ReportId(rows.get(0).getDashboardId()),
                establishmentId,
                toIndicators(rows)));
    }

    @Override
    public Optional<GroupDashboard> findGroupDashboard(String groupId) {
        List<ReportReadModelJpaEntity> rows = reportReadModelJpaRepository
                .findByKindAndScopeId(DashboardKind.GROUP.name(), groupId);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new GroupDashboard(
                new ReportId(rows.get(0).getDashboardId()),
                groupId,
                toIndicators(rows)));
    }

    @Override
    public Optional<AuthorityDashboard> findAuthorityDashboard(String authorityId) {
        List<ReportReadModelJpaEntity> rows = reportReadModelJpaRepository
                .findByKindAndScopeId(DashboardKind.AUTHORITY.name(), authorityId);
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new AuthorityDashboard(
                new ReportId(rows.get(0).getDashboardId()),
                authorityId,
                toIndicators(rows)));
    }

    @Override
    @Transactional
    public void saveEstablishmentDashboard(EstablishmentDashboard dashboard) {
        save(DashboardKind.ESTABLISHMENT, dashboard.id(), dashboard.establishmentId(), dashboard.indicators());
    }

    @Override
    @Transactional
    public void saveGroupDashboard(GroupDashboard dashboard) {
        save(DashboardKind.GROUP, dashboard.id(), dashboard.groupId(), dashboard.indicators());
    }

    @Override
    @Transactional
    public void saveAuthorityDashboard(AuthorityDashboard dashboard) {
        save(DashboardKind.AUTHORITY, dashboard.id(), dashboard.authorityId(), dashboard.indicators());
    }

    private void save(DashboardKind kind, ReportId dashboardId, String scopeId, Map<String, Double> indicators) {
        reportReadModelJpaRepository.deleteByKindAndScopeId(kind.name(), scopeId);
        indicators.forEach((key, value) -> reportReadModelJpaRepository.save(
                new ReportReadModelJpaEntity(UUID.randomUUID(), dashboardId.getId(), kind.name(), scopeId, key, value)));
    }

    private Map<String, Double> toIndicators(List<ReportReadModelJpaEntity> rows) {
        return rows.stream().collect(Collectors.toMap(
                ReportReadModelJpaEntity::getIndicatorKey,
                ReportReadModelJpaEntity::getIndicatorValue));
    }
}
