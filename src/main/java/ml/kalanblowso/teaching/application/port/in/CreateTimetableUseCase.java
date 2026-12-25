package ml.kalanblowso.teaching.application.port.in;

import ml.kalanblowso.teaching.application.command.CreateTimetableCmd;

import java.util.UUID;

public interface CreateTimetableUseCase {
    UUID create(CreateTimetableCmd cmd);
}
