package ml.kalanblowso.identityaccess.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record RoleId(UUID id) {

    public RoleId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static RoleId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new RoleId(UUID.fromString(value));
    }

    public static RoleId of(UUID id) {
        return new RoleId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
