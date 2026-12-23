package ml.kalanblowso.progression.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record ClassCouncilId(UUID id) {

    public ClassCouncilId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ClassCouncilId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new ClassCouncilId(UUID.fromString(value));
    }

    public static ClassCouncilId of(UUID id) {
        return new ClassCouncilId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
