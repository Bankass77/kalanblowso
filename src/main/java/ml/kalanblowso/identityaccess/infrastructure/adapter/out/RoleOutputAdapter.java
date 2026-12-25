package ml.kalanblowso.identityaccess.infrastructure.adapter.out;

import ml.kalanblowso.identityaccess.application.port.output.RoleOutputPort;
import ml.kalanblowso.identityaccess.domain.model.Role;
import ml.kalanblowso.identityaccess.domain.vo.RoleId;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.mapper.UserMapper;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository.RoleJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class RoleOutputAdapter implements RoleOutputPort {

    private final RoleJpaRepository jpaRepository;
    private final UserMapper mapper;

    public RoleOutputAdapter(RoleJpaRepository jpaRepository, UserMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Role> findById(RoleId id) {
        return jpaRepository.findById(id.getId()).map(mapper::roleToDomaine);
    }

    @Override
    public Optional<Role> findByCode(String code) {
        return jpaRepository.findByCode(code).map(mapper::roleToDomaine);
    }

    @Override
    public void save(Role role) {
        jpaRepository.save(mapper.roleToEntity(role));
    }
}
