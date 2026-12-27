package ml.kalanblowso.academicstructure.domain.vo;

import java.util.UUID;

public record PedagogicalGroupId(UUID getId) {
    public PedagogicalGroupId {
        if (getId == null) throw new IllegalArgumentException("L'identifiant du groupe pédagogique est obligatoire");
    }
    public static PedagogicalGroupId generate() { return new PedagogicalGroupId(UUID.randomUUID()); }
}
