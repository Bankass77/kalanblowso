package ml.kalanblowso.reporting.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record ReportId(UUID id) {

    public ReportId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ReportId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new ReportId(UUID.fromString(value));
    }

    public static ReportId of(UUID id) {
        return new ReportId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
