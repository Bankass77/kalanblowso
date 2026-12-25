package ml.kalanblowso.progression.application.command;

import ml.kalanblowso.progression.domain.model.ProgressionDecisionStatus;

import java.util.UUID;

public record RecordProgressionDecisionCmd(
        UUID classCouncilId,
        String learnerId,
        ProgressionDecisionStatus status
) {
}
