package ml.kalanblowso.identityaccess.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.identityaccess.domain.model.Role;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour l'aggregat Role.
 */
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

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public boolean isSysteme() { return systeme; }
    public void setSysteme(boolean systeme) { this.systeme = systeme; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
}
