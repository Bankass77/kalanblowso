package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.identityaccess.domain.model.RoleAssignment;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite JPA pour l'attribution de role scopee d'un compte.
 */
@Setter
@Getter
@Entity
@Table(name = "role_assignment")
public class RoleAssignmentJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "account_id", columnDefinition = "UUID", nullable = false)
    private UUID accountId;

    @Column(name = "role", nullable = false)
    private String role;

    @Column(name = "scope_type", nullable = false)
    private String scopeType;

    @Column(name = "scope_id", nullable = false)
    private String scopeId;

    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    public RoleAssignmentJpaEntity() {
    }

    public RoleAssignmentJpaEntity(UUID id, UUID accountId, String role, String scopeType, String scopeId,
                                   LocalDate validFrom, LocalDate validTo) {
        this.id = id;
        this.accountId = accountId;
        this.role = role;
        this.scopeType = scopeType;
        this.scopeId = scopeId;
        this.validFrom = validFrom;
        this.validTo = validTo;
    }

    public RoleAssignment toDomaine() {
        return new RoleAssignment(new AccountId(accountId), role, scopeType, scopeId, validFrom, validTo);
    }
}
