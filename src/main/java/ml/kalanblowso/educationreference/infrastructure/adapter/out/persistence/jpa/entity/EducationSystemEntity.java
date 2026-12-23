package ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.educationreference.domain.model.EducationSystem;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour l'aggregat EducationSystem.
 */
@Setter
@Getter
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

    public EducationSystem toDomaine() {
        return new EducationSystem(
                new ReferenceId(id),
                code, nom, pays, actif
        );
    }
}
