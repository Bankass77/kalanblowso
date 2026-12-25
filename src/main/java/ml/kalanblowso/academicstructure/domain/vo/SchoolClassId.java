package ml.kalanblowso.academicstructure.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record SchoolClassId(UUID id) {

    public SchoolClassId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static SchoolClassId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new SchoolClassId(UUID.fromString(value));
    }

    public static SchoolClassId of(UUID id) {
        return new SchoolClassId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
