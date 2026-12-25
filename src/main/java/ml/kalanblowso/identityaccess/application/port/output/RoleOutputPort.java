package ml.kalanblowso.identityaccess.application.port.output;

import ml.kalanblowso.identityaccess.domain.model.Role;
import ml.kalanblowso.identityaccess.domain.vo.RoleId;

import java.util.Optional;

public interface RoleOutputPort {
    Optional<Role> findById(RoleId id);
    Optional<Role> findByCode(String code);
    void save(Role role);
}
