package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.identityaccess.domain.model.LoginSourceThrottle;

import java.time.Instant;

/**
 * Entite JPA du compteur d'echecs par source d'authentification.
 */
@Setter
@Getter
@Entity
@Table(name = "login_source_throttle")
public class LoginSourceThrottleJpaEntity {

    @Id
    @Column(name = "source_key", nullable = false)
    private String sourceKey;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    public LoginSourceThrottleJpaEntity() {
    }

    public LoginSourceThrottle toDomaine() {
        return new LoginSourceThrottle(sourceKey, failedAttempts, lockedUntil);
    }
}
