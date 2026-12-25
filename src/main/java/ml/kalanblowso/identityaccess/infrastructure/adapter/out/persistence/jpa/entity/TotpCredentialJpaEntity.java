package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.identityaccess.domain.model.TotpCredential;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

import java.time.Instant;
import java.util.UUID;

/**
 * Entite JPA du facteur TOTP. Le secret n'existe en base que chiffre.
 */
@Setter
@Getter
@Entity
@Table(name = "totp_credential")
public class TotpCredentialJpaEntity {

    @Id
    @Column(name = "account_id", columnDefinition = "UUID")
    private UUID accountId;

    @Column(name = "encrypted_secret", nullable = false)
    private String encryptedSecret;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "last_accepted_step", nullable = false)
    private long lastAcceptedStep;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    public TotpCredentialJpaEntity() {
    }

    public TotpCredential toDomaine() {
        return new TotpCredential(new AccountId(accountId), encryptedSecret, active,
                lastAcceptedStep, failedAttempts, lockedUntil);
    }
}
