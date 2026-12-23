package ml.kalanblowso.assessment.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record ReportCardId(UUID id) {

    public ReportCardId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static ReportCardId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new ReportCardId(UUID.fromString(value));
    }

    public static ReportCardId of(UUID id) {
        return new ReportCardId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
