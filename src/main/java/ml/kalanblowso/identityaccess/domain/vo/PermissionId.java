package ml.kalanblowso.identityaccess.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record PermissionId(UUID id) {

    public PermissionId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static PermissionId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new PermissionId(UUID.fromString(value));
    }

    public static PermissionId of(UUID id) {
        return new PermissionId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
