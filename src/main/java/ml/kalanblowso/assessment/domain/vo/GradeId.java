package ml.kalanblowso.assessment.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record GradeId(UUID id) {

    public GradeId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static GradeId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new GradeId(UUID.fromString(value));
    }

    public static GradeId of(UUID id) {
        return new GradeId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
