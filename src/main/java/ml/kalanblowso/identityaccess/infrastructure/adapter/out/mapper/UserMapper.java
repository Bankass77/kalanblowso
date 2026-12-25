package ml.kalanblowso.identityaccess.infrastructure.adapter.out.mapper;

import ml.kalanblowso.identityaccess.domain.model.Role;
import ml.kalanblowso.identityaccess.domain.model.User;
import ml.kalanblowso.identityaccess.domain.vo.RoleId;
import ml.kalanblowso.identityaccess.domain.vo.UserId;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.RoleEntity;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    @Named("userIdToUuid")
    static UUID userIdToUuid(UserId id) {
        return id != null ? id.getId() : null;
    }

    @Named("uuidToUserId")
    static UserId uuidToUserId(UUID uuid) {
        return uuid != null ? new UserId(uuid) : null;
    }

    @Named("roleIdToUuid")
    static UUID roleIdToUuid(RoleId id) {
        return id != null ? id.getId() : null;
    }

    @Named("uuidToRoleId")
    static RoleId uuidToRoleId(UUID uuid) {
        return uuid != null ? new RoleId(uuid) : null;
    }

    @Mapping(target = "id", source = "domaine.id", qualifiedByName = "userIdToUuid")
    UserEntity toEntity(User domaine);

    @Mapping(target = "id", source = "entity.id", qualifiedByName = "uuidToUserId")
    User toDomaine(UserEntity entity);

    @Mapping(target = "id", source = "entity.id", qualifiedByName = "uuidToRoleId")
    Role toDomaine(RoleEntity entity);

    @Mapping(target = "id", source = "domaine.id", qualifiedByName = "roleIdToUuid")
    RoleEntity toEntity(Role domaine);

    @Mapping(target = "id", source = "domaine.id", qualifiedByName = "roleIdToUuid")
    RoleEntity roleToEntity(Role domaine);

    @Mapping(target = "id", source = "entity.id", qualifiedByName = "uuidToRoleId")
    Role roleToDomaine(RoleEntity entity);
}
