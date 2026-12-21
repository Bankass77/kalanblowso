package ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.educationreference.domain.model.EducationSystem;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour l'aggregat EducationSystem.
 */
@Entity
@Table(name = "education_system", uniqueConstraints = @UniqueConstraint(columnNames = "code"))
public class EducationSystemEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "pays", nullable = false)
    private String pays;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    public EducationSystemEntity() {
    }

    public EducationSystemEntity(UUID id, String code, String nom, String pays, boolean actif) {
        this.id = id;
        this.code = code;
        this.nom = nom;
        this.pays = pays;
        this.actif = actif;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPays() { return pays; }
    public void setPays(String pays) { this.pays = pays; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public EducationSystem toDomaine() {
        return new EducationSystem(
                new ml.kalanblowso.educationreference.domain.vo.ReferenceId(id),
                code, nom, pays, actif
        );
    }
}
