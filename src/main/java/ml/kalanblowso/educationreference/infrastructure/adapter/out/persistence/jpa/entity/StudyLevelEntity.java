package ml.kalanblowso.educationreference.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.educationreference.domain.model.StudyLevel;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour StudyLevel.
 */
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

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getCycleId() { return cycleId; }
    public void setCycleId(UUID cycleId) { this.cycleId = cycleId; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public int getOrdre() { return ordre; }
    public void setOrdre(int ordre) { this.ordre = ordre; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public StudyLevel toDomaine() {
        return new StudyLevel(
                new ml.kalanblowso.educationreference.domain.vo.ReferenceId(id),
                new ml.kalanblowso.educationreference.domain.vo.ReferenceId(cycleId),
                libelle, ordre, actif
        );
    }
}
