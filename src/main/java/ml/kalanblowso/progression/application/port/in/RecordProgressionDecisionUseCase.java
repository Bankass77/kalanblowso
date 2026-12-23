package ml.kalanblowso.progression.application.port.in;

import ml.kalanblowso.progression.application.command.RecordProgressionDecisionCmd;

public interface RecordProgressionDecisionUseCase {
    void record(RecordProgressionDecisionCmd cmd);
}
