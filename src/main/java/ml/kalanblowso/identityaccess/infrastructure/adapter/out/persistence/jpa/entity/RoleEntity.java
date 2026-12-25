package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * Entite JPA pour l'aggregat Role.
 */
@Setter
@Getter
@Entity
@Table(name = "role", uniqueConstraints = @UniqueConstraint(columnNames = "code"))
public class RoleEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "libelle", nullable = false)
    private String libelle;

    @Column(name = "systeme", nullable = false)
    private boolean systeme;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    public RoleEntity() {
    }

    public RoleEntity(UUID id, String code, String libelle, boolean systeme, boolean actif) {
        this.id = id;
        this.code = code;
        this.libelle = libelle;
        this.systeme = systeme;
        this.actif = actif;
    }

}
