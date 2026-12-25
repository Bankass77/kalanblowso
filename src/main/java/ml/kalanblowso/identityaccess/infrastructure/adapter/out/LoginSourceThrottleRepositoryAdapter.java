package ml.kalanblowso.identityaccess.infrastructure.adapter.out;

import ml.kalanblowso.identityaccess.application.port.output.LoginSourceThrottleRepository;
import ml.kalanblowso.identityaccess.domain.model.LoginSourceThrottle;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.LoginSourceThrottleJpaEntity;
import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository.LoginSourceThrottleJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class LoginSourceThrottleRepositoryAdapter implements LoginSourceThrottleRepository {

    private final LoginSourceThrottleJpaRepository throttleJpaRepository;

    public LoginSourceThrottleRepositoryAdapter(LoginSourceThrottleJpaRepository throttleJpaRepository) {
        this.throttleJpaRepository = throttleJpaRepository;
    }

    @Override
    public Optional<LoginSourceThrottle> findBySourceKey(String sourceKey) {
        return throttleJpaRepository.findById(sourceKey).map(LoginSourceThrottleJpaEntity::toDomaine);
    }

    @Override
    @Transactional
    public void save(LoginSourceThrottle throttle) {
        LoginSourceThrottleJpaEntity entity = throttleJpaRepository.findById(throttle.sourceKey())
                .orElseGet(LoginSourceThrottleJpaEntity::new);
        entity.setSourceKey(throttle.sourceKey());
        entity.setFailedAttempts(throttle.failedAttempts());
        entity.setLockedUntil(throttle.lockedUntil());
        throttleJpaRepository.save(entity);
    }
}
