package ml.kalanblowso.finance.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

public record InvoiceId(UUID id) {

    public InvoiceId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static InvoiceId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new InvoiceId(UUID.fromString(value));
    }

    public static InvoiceId of(UUID id) {
        return new InvoiceId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
