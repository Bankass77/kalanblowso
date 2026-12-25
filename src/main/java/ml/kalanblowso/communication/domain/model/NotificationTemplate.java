package ml.kalanblowso.communication.domain.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Modele de notification avec variables de personnalisation.
 */
public record NotificationTemplate(
        UUID id,
        String name,
        String channel,
        String template
) {
    public NotificationTemplate {
        Objects.requireNonNull(id, "L'identifiant est obligatoire");
        Objects.requireNonNull(name, "Le nom est obligatoire");
        Objects.requireNonNull(channel, "Le canal est obligatoire");
        Objects.requireNonNull(template, "Le template est obligatoire");
    }
}
