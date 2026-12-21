package ml.kalanblowso.organization.infrastructure.adapter.out.mapper;

import ml.kalanblowso.organization.domain.model.Etablissement;
import ml.kalanblowso.organization.infrastructure.adapter.out.mapper.config.MapperConfig;
import ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity.EtablissementEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper MapStruct entre EtablissementEntity (JPA) et Etablissement (domaine).
 */
@Mapper(uses = MapperConfig.class, componentModel = "spring")
public interface EtablissementMapper {

    @Mapping(target = "id", source = "domaine.id", qualifiedByName = "idToUuid")
    @Mapping(target = "typeEtablissementId", source = "domaine.typeEtablissementId", qualifiedByName = "idToUuid")
    @Mapping(target = "statutJuridiqueId", source = "domaine.statutJuridiqueId", qualifiedByName = "idToUuid")
    EtablissementEntity toEntity(Etablissement domaine);

    @Mapping(target = "id", source = "entity.id", qualifiedByName = "uuidToId")
    @Mapping(target = "typeEtablissementId", source = "entity.typeEtablissementId", qualifiedByName = "uuidToId")
    @Mapping(target = "statutJuridiqueId", source = "entity.statutJuridiqueId", qualifiedByName = "uuidToId")
    Etablissement toDomaine(EtablissementEntity entity);
}
