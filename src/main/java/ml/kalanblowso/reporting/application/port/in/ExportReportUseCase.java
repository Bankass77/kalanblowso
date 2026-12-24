package ml.kalanblowso.reporting.application.port.in;

import ml.kalanblowso.reporting.application.command.ExportReportCmd;

public interface ExportReportUseCase {
    String export(ExportReportCmd cmd);
}
