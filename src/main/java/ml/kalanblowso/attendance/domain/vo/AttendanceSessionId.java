package ml.kalanblowso.attendance.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record AttendanceSessionId(UUID id) {

    public AttendanceSessionId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static AttendanceSessionId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new AttendanceSessionId(UUID.fromString(value));
    }

    public static AttendanceSessionId of(UUID id) {
        return new AttendanceSessionId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
