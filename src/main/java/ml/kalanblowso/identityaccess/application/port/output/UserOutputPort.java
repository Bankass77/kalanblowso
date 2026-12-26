package ml.kalanblowso.identityaccess.application.port.output;

import ml.kalanblowso.identityaccess.domain.model.User;
import ml.kalanblowso.identityaccess.domain.vo.UserId;

import java.util.List;
import java.util.Optional;

public interface UserOutputPort {
    Optional<User> findById(UserId id);
    Optional<User> findByLogin(String login);
    boolean existsByLogin(String login);
    void save(User user);
    void delete(User user);
    List<User> findByActif(boolean actif);
    List<User> findAll();
}
