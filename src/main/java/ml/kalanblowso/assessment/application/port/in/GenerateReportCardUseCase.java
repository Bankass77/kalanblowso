package ml.kalanblowso.assessment.application.port.in;

import ml.kalanblowso.assessment.application.command.GenerateReportCardCmd;
import ml.kalanblowso.assessment.domain.model.ReportCard;

public interface GenerateReportCardUseCase {
    ReportCard generate(GenerateReportCardCmd cmd);
}
