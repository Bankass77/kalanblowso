package ml.kalanblowso.schoolyear.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record SchoolYearId(UUID id) {

    public SchoolYearId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static SchoolYearId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new SchoolYearId(UUID.fromString(value));
    }

    public static SchoolYearId of(UUID id) {
        return new SchoolYearId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
