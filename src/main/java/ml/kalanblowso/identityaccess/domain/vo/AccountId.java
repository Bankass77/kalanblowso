package ml.kalanblowso.identityaccess.domain.vo;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

/**
 * Identifiant immuable d'un compte. C'est lui qui devient le `sub` des tokens
 * (jamais un email, un numero national ou un matricule — IA-03).
 */
public record AccountId(UUID id) {

    public AccountId {
        Objects.requireNonNull(id, "L'identifiant ne peut pas être null");
    }

    @JsonValue
    public UUID getId() {
        return id;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static AccountId of(String value) {
        Objects.requireNonNull(value, "L'identifiant ne peut pas être nul");
        return new AccountId(UUID.fromString(value));
    }

    public static AccountId of(UUID id) {
        return new AccountId(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
