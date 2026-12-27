package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.academicstructure.domain.model.ProgramLevel;
import ml.kalanblowso.academicstructure.domain.vo.ProgramId;

import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "program_level")
public class ProgramLevelEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "program_id", columnDefinition = "UUID", nullable = false)
    private UUID programId;

    @Column(name = "libelle", nullable = false)
    private String libelle;

    @Column(name = "ordre", nullable = false)
    private int ordre;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    public ProgramLevelEntity() {}

    public ProgramLevelEntity(UUID id, UUID programId, String libelle, int ordre, boolean actif) {
        this.id = id;
        this.programId = programId;
        this.libelle = libelle;
        this.ordre = ordre;
        this.actif = actif;
    }

    public ProgramLevel toDomaine() {
        return new ProgramLevel(id, new ProgramId(programId), libelle, ordre, actif);
    }

    public static ProgramLevelEntity fromDomain(ProgramLevel level) {
        return new ProgramLevelEntity(level.id(), level.programId().getId(), level.libelle(), level.ordre(), level.actif());
    }
}
