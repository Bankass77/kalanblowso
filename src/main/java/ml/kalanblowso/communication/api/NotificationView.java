package ml.kalanblowso.communication.api;

import ml.kalanblowso.communication.domain.vo.NotificationId;

public record NotificationView(
        NotificationId id,
        String recipientId,
        String channel,
        String content,
        String status
) {
}
