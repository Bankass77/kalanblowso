package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.academicstructure.domain.model.Program;
import ml.kalanblowso.academicstructure.domain.vo.ProgramId;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour Program.
 */
@Setter
@Getter
@Entity
@Table(name = "program", uniqueConstraints = @UniqueConstraint(columnNames = "code"))
public class ProgramEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "etablissement_id", columnDefinition = "UUID", nullable = false)
    private String etablissementId;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    public ProgramEntity() {
    }

    public ProgramEntity(UUID id, String code, String nom, String etablissementId, boolean actif) {
        this.id = id;
        this.code = code;
        this.nom = nom;
        this.etablissementId = etablissementId;
        this.actif = actif;
    }

    public Program toDomaine() {
        return new Program(
                new ProgramId(id),
                code, nom, etablissementId, actif
        );
    }
}
