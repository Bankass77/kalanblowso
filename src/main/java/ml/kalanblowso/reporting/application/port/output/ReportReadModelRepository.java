package ml.kalanblowso.reporting.application.port.output;

import ml.kalanblowso.reporting.domain.model.AuthorityDashboard;
import ml.kalanblowso.reporting.domain.model.EstablishmentDashboard;
import ml.kalanblowso.reporting.domain.model.GroupDashboard;

import java.util.Optional;

public interface ReportReadModelRepository {
    Optional<EstablishmentDashboard> findEstablishmentDashboard(String establishmentId);
    Optional<GroupDashboard> findGroupDashboard(String groupId);
    Optional<AuthorityDashboard> findAuthorityDashboard(String authorityId);
    void saveEstablishmentDashboard(EstablishmentDashboard dashboard);
    void saveGroupDashboard(GroupDashboard dashboard);
    void saveAuthorityDashboard(AuthorityDashboard dashboard);
}
