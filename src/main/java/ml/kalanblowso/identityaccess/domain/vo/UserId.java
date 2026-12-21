package ml.kalanblowso.identityaccess.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

/**
 * Identifiant métier immuable pour un utilisateur, base sur un UUID.
 */
public record UserId(UUID id) {

    public UserId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static UserId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new UserId(UUID.fromString(value));
    }

    public static UserId of(UUID id) {
        return new UserId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
