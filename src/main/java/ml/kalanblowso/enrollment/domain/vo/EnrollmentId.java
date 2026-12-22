package ml.kalanblowso.enrollment.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record EnrollmentId(UUID id) {

    public EnrollmentId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static EnrollmentId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new EnrollmentId(UUID.fromString(value));
    }

    public static EnrollmentId of(UUID id) {
        return new EnrollmentId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
