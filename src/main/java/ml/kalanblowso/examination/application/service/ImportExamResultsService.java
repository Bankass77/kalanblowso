package ml.kalanblowso.examination.application.service;

import org.springframework.stereotype.Service;

import ml.kalanblowso.examination.application.command.ImportExamResultsCmd;
import ml.kalanblowso.examination.application.port.in.ImportExamResultsUseCase;
import ml.kalanblowso.examination.application.port.output.ExamResultRepository;
import ml.kalanblowso.examination.domain.model.ExamResult;

@Service
public class ImportExamResultsService implements ImportExamResultsUseCase {

    private final ExamResultRepository repository;

    public ImportExamResultsService(ExamResultRepository repository) {
        this.repository = repository;
    }

    @Override
    public void importResults(ImportExamResultsCmd cmd) {
        boolean duplicate = repository.findByCampaignId(cmd.campaignId()).stream()
                .anyMatch(existing -> existing.candidateId().equals(cmd.candidateId())
                        && existing.examCode().equals(cmd.examCode()));
        if (duplicate) {
            throw new IllegalArgumentException("doublon: resultat deja enregistre pour ce candidat a cet examen");
        }
        ExamResult result = new ExamResult(
                cmd.campaignId(),
                cmd.candidateId(),
                cmd.examCode(),
                cmd.score()
        );
        repository.save(result);
    }
}
