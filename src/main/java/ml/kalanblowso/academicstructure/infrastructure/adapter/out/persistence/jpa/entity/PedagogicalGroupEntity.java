package ml.kalanblowso.academicstructure.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.academicstructure.domain.model.PedagogicalGroup;
import ml.kalanblowso.academicstructure.domain.vo.PedagogicalGroupId;
import ml.kalanblowso.academicstructure.domain.vo.SchoolClassId;

import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "pedagogical_group")
public class PedagogicalGroupEntity {
    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "school_class_id", columnDefinition = "UUID", nullable = false)
    private UUID schoolClassId;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "libelle", nullable = false)
    private String libelle;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    public PedagogicalGroupEntity() {}

    public PedagogicalGroupEntity(UUID id, UUID schoolClassId, String code, String libelle, boolean actif) {
        this.id = id;
        this.schoolClassId = schoolClassId;
        this.code = code;
        this.libelle = libelle;
        this.actif = actif;
    }

    public PedagogicalGroup toDomaine() {
        return new PedagogicalGroup(new PedagogicalGroupId(id), new SchoolClassId(schoolClassId), code, libelle, actif);
    }
}
