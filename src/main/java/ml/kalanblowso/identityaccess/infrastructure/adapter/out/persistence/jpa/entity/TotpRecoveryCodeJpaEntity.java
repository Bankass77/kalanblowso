package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.identityaccess.domain.model.TotpRecoveryCode;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

import java.time.Instant;
import java.util.UUID;

/**
 * Entite JPA d'un code de secours TOTP (hash uniquement, usage unique).
 */
@Setter
@Getter
@Entity
@Table(name = "totp_recovery_code")
public class TotpRecoveryCodeJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "account_id", columnDefinition = "UUID", nullable = false)
    private UUID accountId;

    @Column(name = "code_hash", nullable = false)
    private String codeHash;

    @Column(name = "used_at")
    private Instant usedAt;

    public TotpRecoveryCodeJpaEntity() {
    }

    public TotpRecoveryCodeJpaEntity(UUID id, UUID accountId, String codeHash, Instant usedAt) {
        this.id = id;
        this.accountId = accountId;
        this.codeHash = codeHash;
        this.usedAt = usedAt;
    }

    public TotpRecoveryCode toDomaine() {
        return new TotpRecoveryCode(new AccountId(accountId), codeHash, usedAt);
    }
}
