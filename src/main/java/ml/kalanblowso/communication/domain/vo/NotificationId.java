package ml.kalanblowso.communication.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record NotificationId(UUID id) {

    public NotificationId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static NotificationId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new NotificationId(UUID.fromString(value));
    }

    public static NotificationId of(UUID id) {
        return new NotificationId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
