package ml.kalanblowso.organization.infrastructure.adapter.out.mapper.config;

import ml.kalanblowso.organization.domain.vo.Id;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

/**
 * Configuration MapStruct avec des méthodes de conversion personnalisées.
 * Notamment pour convertir entre Id (wrapper domaine) et UUID (entité JPA).
 */
public final class MapperConfig {

    private MapperConfig() {
    }

    @Named("idToUuid")
    public static UUID idToUuid(Id id) {
        return id != null ? id.getId() : null;
    }

    @Named("uuidToId")
    public static Id uuidToId(UUID uuid) {
        return uuid != null ? new Id(uuid) : null;
    }

    public static final MapperConfig INSTANCE = Mappers.getMapper(MapperConfig.class);
}
