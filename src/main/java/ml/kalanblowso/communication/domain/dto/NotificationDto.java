package ml.kalanblowso.communication.domain.dto;

import ml.kalanblowso.communication.domain.vo.NotificationId;

import java.util.UUID;

public record NotificationDto(
        NotificationId id,
        String recipientId,
        String channel,
        String content,
        String status
) {
}
