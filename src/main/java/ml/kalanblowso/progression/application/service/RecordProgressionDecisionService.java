package ml.kalanblowso.progression.application.service;

import org.springframework.stereotype.Service;

import ml.kalanblowso.progression.application.command.RecordProgressionDecisionCmd;
import ml.kalanblowso.progression.application.port.in.RecordProgressionDecisionUseCase;
import ml.kalanblowso.progression.application.port.output.ClassCouncilRepository;
import ml.kalanblowso.progression.application.port.output.ProgressionDecisionRepository;
import ml.kalanblowso.progression.domain.model.ProgressionDecision;
import ml.kalanblowso.progression.domain.model.ProgressionDecisionStatus;

import java.util.UUID;

@Service
public class RecordProgressionDecisionService implements RecordProgressionDecisionUseCase {

    private final ClassCouncilRepository councilRepository;
    private final ProgressionDecisionRepository decisionRepository;

    public RecordProgressionDecisionService(ClassCouncilRepository councilRepository,
                                            ProgressionDecisionRepository decisionRepository) {
        this.councilRepository = councilRepository;
        this.decisionRepository = decisionRepository;
    }

    @Override
    public void recordProgressionOfStudent(RecordProgressionDecisionCmd cmd) {
        if (!councilRepository.existsById(cmd.classCouncilId())) {
            throw new IllegalArgumentException("conseil de classe introuvable");
        }
        if (cmd.learnerId() == null || cmd.learnerId().isBlank()) {
            throw new IllegalArgumentException("données incomplètes: identifiant apprenant manquant");
        }
        ProgressionDecision decision = new ProgressionDecision(
                UUID.randomUUID(),
                cmd.classCouncilId(),
                cmd.learnerId(),
                cmd.status()
        );
        decisionRepository.save(decision);
    }
}
