package ml.kalanblowso.organization.domain.vo;

import java.util.UUID;

public class Id {
    private final UUID id;

    public Id(UUID id) {
        this.id = id;
    }

    public UUID getId() {
        return id;
    }

    public static Id of(UUID id) {
        return new Id(id);
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
