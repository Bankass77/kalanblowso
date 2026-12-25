package ml.kalanblowso.educationreference.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record ReferenceId(UUID id) {

    public ReferenceId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ReferenceId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new ReferenceId(UUID.fromString(value));
    }

    public static ReferenceId of(UUID id) {
        return new ReferenceId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
