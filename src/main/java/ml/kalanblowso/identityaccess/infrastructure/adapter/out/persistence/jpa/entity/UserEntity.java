package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * Entite JPA pour l'aggregat User.
 */
@Setter
@Getter
@Entity
@Table(name = "app_user", uniqueConstraints = @UniqueConstraint(columnNames = "login"))
public class UserEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "login", nullable = false, unique = true)
    private String login;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    public UserEntity() {
    }

    public UserEntity(UUID id, String login, String passwordHash, boolean actif) {
        this.id = id;
        this.login = login;
        this.passwordHash = passwordHash;
        this.actif = actif;
    }

}
