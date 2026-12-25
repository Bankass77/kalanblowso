package ml.kalanblowso.studentregistry.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record LearnerId(UUID id) {

    public LearnerId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static LearnerId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new LearnerId(UUID.fromString(value));
    }

    public static LearnerId of(UUID id) {
        return new LearnerId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
