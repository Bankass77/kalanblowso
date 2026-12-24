package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.identityaccess.domain.model.Account;
import ml.kalanblowso.identityaccess.domain.model.AccountStatus;
import ml.kalanblowso.identityaccess.domain.vo.AccountId;
import ml.kalanblowso.identityaccess.domain.vo.PersonRef;

import java.util.UUID;

/**
 * Entite JPA pour l'agregat Account.
 * Le login (email normalise ou username genere) est unique en base.
 */
@Setter
@Getter
@Entity
@Table(name = "account", uniqueConstraints = @UniqueConstraint(columnNames = "login"))
public class AccountJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "login", nullable = false, unique = true)
    private String login;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AccountStatus status;

    @Column(name = "person_ref_type")
    private String personRefType;

    @Column(name = "person_ref_id", columnDefinition = "UUID")
    private UUID personRefId;

    public AccountJpaEntity() {
    }

    public AccountJpaEntity(UUID id, String login, AccountStatus status, String personRefType, UUID personRefId) {
        this.id = id;
        this.login = login;
        this.status = status;
        this.personRefType = personRefType;
        this.personRefId = personRefId;
    }

    public Account toDomaine() {
        PersonRef personRef = personRefId == null ? null : new PersonRef(personRefType, personRefId);
        return new Account(new AccountId(id), login, status, personRef);
    }
}
