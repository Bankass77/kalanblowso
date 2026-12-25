package ml.kalanblowso.reporting.api;

import java.util.Optional;

/**
 * Facade publique du module reporting (lecture des tableaux de bord).
 */
public interface ReportingFacade {
    Optional<DashboardView> findDashboard(String establishmentId);
    Optional<DashboardView> findGroupDashboard(String groupId);
    Optional<DashboardView> findAuthorityDashboard(String authorityId);
}
