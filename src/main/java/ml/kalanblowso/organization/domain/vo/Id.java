package ml.kalanblowso.organization.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

/**
 * Identifiant métier immuable basé sur un UUID.
 * Sérialisé/désérialisé en chaîne de caractères JSON pour les API REST.
 */
public record Id(UUID id) {

    public Id {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static Id of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new Id(UUID.fromString(value));
    }

    public static Id of(UUID id) {
        return new Id(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Id id1 = (Id) o;
        return Objects.equals(id, id1.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
