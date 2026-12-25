package ml.kalanblowso.communication.application.command;

import java.util.UUID;

public record SendNotificationCmd(
        UUID id,
        String recipientId,
        String channel,
        String content
) {
}
