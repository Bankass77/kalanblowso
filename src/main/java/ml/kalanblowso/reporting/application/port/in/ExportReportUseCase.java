package ml.kalanblowso.reporting.application.port.in;

import ml.kalanblowso.reporting.application.command.ExportReportCmd;

import java.util.Set;

public interface ExportReportUseCase {
    String export(ExportReportCmd cmd, Set<String> requesterRoles);
}
