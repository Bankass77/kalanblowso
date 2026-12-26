package ml.kalanblowso.identityaccess.infrastructure.adapter.out;

import ml.kalanblowso.identityaccess.application.port.output.UserOutputPort;
import ml.kalanblowso.identityaccess.domain.model.User;
import ml.kalanblowso.identityaccess.domain.vo.UserId;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.mapper.UserMapper;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class UserOutputAdapter implements UserOutputPort {

    private final UserJpaRepository jpaRepository;
    private final UserMapper mapper;

    public UserOutputAdapter(UserJpaRepository jpaRepository, UserMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<User> findById(UserId id) {
        return jpaRepository.findById(id.getId()).map(mapper::toDomaine);
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return jpaRepository.findByLogin(login).map(mapper::toDomaine);
    }

    @Override
    public boolean existsByLogin(String login) {
        return jpaRepository.existsByLogin(login);
    }

    @Override
    public void save(User user) {
        jpaRepository.save(mapper.toEntity(user));
    }

    @Override
    public void delete(User user) {
        jpaRepository.delete(mapper.toEntity(user));
    }

    @Override
    public List<User> findByActif(boolean actif) {
        return jpaRepository.findByActif(actif).stream()
                .map(mapper::toDomaine)
                .toList();
    }

    @Override
    public List<User> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomaine)
                .toList();
    }
}
