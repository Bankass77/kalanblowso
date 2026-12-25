package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.repository;

import ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity.LoginSourceThrottleJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoginSourceThrottleJpaRepository extends JpaRepository<LoginSourceThrottleJpaEntity, String> {
}
