package ml.kalanblowso.teaching.application.port.in;

import ml.kalanblowso.teaching.application.command.DuplicateTimetableCmd;
import ml.kalanblowso.teaching.application.service.DuplicateTimetableResult;

public interface DuplicateTimetableUseCase {
    DuplicateTimetableResult preview(DuplicateTimetableCmd cmd);
    DuplicateTimetableResult execute(DuplicateTimetableCmd cmd);
}
