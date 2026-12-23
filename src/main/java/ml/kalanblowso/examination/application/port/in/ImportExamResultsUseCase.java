package ml.kalanblowso.examination.application.port.in;

import ml.kalanblowso.examination.application.command.ImportExamResultsCmd;

public interface ImportExamResultsUseCase {
    void importResults(ImportExamResultsCmd cmd);
}
