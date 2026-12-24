package ml.kalanblowso.attendance.application.port.in;

import ml.kalanblowso.attendance.application.command.RecordPresenceCmd;

public interface RecordPresenceUseCase {
    void recordPresence(RecordPresenceCmd cmd);
}
