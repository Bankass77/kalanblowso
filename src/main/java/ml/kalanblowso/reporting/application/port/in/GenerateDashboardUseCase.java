package ml.kalanblowso.reporting.application.port.in;

import ml.kalanblowso.reporting.application.command.GenerateDashboardCmd;
import ml.kalanblowso.reporting.domain.vo.ReportId;

public interface GenerateDashboardUseCase {
    ReportId generate(GenerateDashboardCmd cmd);
}
