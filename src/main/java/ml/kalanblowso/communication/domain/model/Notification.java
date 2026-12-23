package ml.kalanblowso.communication.domain.model;

import ml.kalanblowso.communication.domain.vo.NotificationId;

import java.util.Objects;
import java.util.UUID;

/**
 * Notification envoyee a un destinataire via un canal donne.
 */
public record Notification(
        NotificationId id,
        String recipientId,
        String channel,
        String content
) {
    public Notification {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(recipientId, "Le destinataire est obligatoire");
        Objects.requireNonNull(channel, "Le canal est obligatoire");
        Objects.requireNonNull(content, "Le contenu est obligatoire");
    }
}
