package ml.kalanblowso.attendance.application.port.in;

import ml.kalanblowso.attendance.application.command.JustifyAbsenceCmd;

public interface JustifyAbsenceUseCase {
    void justify(JustifyAbsenceCmd cmd);
}
