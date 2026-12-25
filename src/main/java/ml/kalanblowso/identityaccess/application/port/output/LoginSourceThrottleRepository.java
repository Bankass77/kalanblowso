package ml.kalanblowso.identityaccess.application.port.output;

import ml.kalanblowso.identityaccess.domain.model.LoginSourceThrottle;

import java.util.Optional;

public interface LoginSourceThrottleRepository {
    Optional<LoginSourceThrottle> findBySourceKey(String sourceKey);
    void save(LoginSourceThrottle throttle);
}
