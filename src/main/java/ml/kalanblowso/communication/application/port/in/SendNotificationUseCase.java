package ml.kalanblowso.communication.application.port.in;

import ml.kalanblowso.communication.application.command.SendNotificationCmd;

public interface SendNotificationUseCase {
    void send(SendNotificationCmd cmd);
}
