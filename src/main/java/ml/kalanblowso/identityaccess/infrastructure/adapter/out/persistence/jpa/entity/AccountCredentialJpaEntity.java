package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.identityaccess.domain.model.AccountCredential;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

import java.time.Instant;
import java.util.UUID;

/**
 * Entite JPA du secret d'un compte. Seul le hash de l'invitation est
 * persiste, jamais le token en clair.
 */
@Setter
@Getter
@Entity
@Table(name = "account_credential")
public class AccountCredentialJpaEntity {

    @Id
    @Column(name = "account_id", columnDefinition = "UUID")
    private UUID accountId;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "locked_until")
    private Instant lockedUntil;

    @Column(name = "invitation_token_hash")
    private String invitationTokenHash;

    @Column(name = "invitation_expires_at")
    private Instant invitationExpiresAt;

    public AccountCredentialJpaEntity() {
    }

    public AccountCredential toDomaine() {
        return new AccountCredential(new AccountId(accountId), passwordHash, failedAttempts,
                lockedUntil, invitationTokenHash, invitationExpiresAt);
    }
}
