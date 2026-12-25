package ml.kalanblowso.assessment.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record EvaluationId(UUID id) {

    public EvaluationId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static EvaluationId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new EvaluationId(UUID.fromString(value));
    }

    public static EvaluationId of(UUID id) {
        return new EvaluationId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
