package ml.kalanblowso.communication.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Statut de livraison d'une notification.
 */
public record NotificationDelivery(
        UUID id,
        UUID notificationId,
        String status,
        String errorMessage
) {
    public NotificationDelivery {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(notificationId, "L'identifiant notification est obligatoire");
        Objects.requireNonNull(status, "Le statut est obligatoire");
    }
}
