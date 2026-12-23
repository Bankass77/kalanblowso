package ml.kalanblowso.examination.application.service;

import ml.kalanblowso.examination.application.command.ImportExamResultsCmd;
import ml.kalanblowso.examination.application.port.in.ImportExamResultsUseCase;
import ml.kalanblowso.examination.application.port.output.ExamResultRepository;
import ml.kalanblowso.examination.domain.model.ExamResult;

import java.util.UUID;

public class ImportExamResultsService implements ImportExamResultsUseCase {

    private final ExamResultRepository repository;

    public ImportExamResultsService(ExamResultRepository repository) {
        this.repository = repository;
    }

    @Override
    public void importResults(ImportExamResultsCmd cmd) {
        ExamResult result = new ExamResult(
                cmd.campaignId(),
                cmd.candidateId(),
                cmd.examCode(),
                cmd.score()
        );
        repository.save(result);
    }
}
