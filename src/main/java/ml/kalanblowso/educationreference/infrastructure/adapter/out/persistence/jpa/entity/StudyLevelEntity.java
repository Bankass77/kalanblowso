package ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.educationreference.domain.model.StudyLevel;
import ml.kalanblowso.educationreference.domain.vo.ReferenceId;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour StudyLevel.
 */
@Setter
@Getter
@Entity
@Table(name = "study_level")
public class StudyLevelEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "cycle_id", columnDefinition = "UUID", nullable = false)
    private UUID cycleId;

    @Column(name = "libelle", nullable = false)
    private String libelle;

    @Column(name = "ordre", nullable = false)
    private int ordre;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    public StudyLevelEntity() {
    }

    public StudyLevelEntity(UUID id, UUID cycleId, String libelle, int ordre, boolean actif) {
        this.id = id;
        this.cycleId = cycleId;
        this.libelle = libelle;
        this.ordre = ordre;
        this.actif = actif;
    }

    public StudyLevel toDomaine() {
        return new StudyLevel(
                new ReferenceId(id),
                new ReferenceId(cycleId),
                libelle, ordre, actif
        );
    }
}
