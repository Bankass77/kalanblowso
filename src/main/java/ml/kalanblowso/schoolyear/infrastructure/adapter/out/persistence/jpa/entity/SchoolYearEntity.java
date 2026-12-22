package ml.kalanblowso.schoolyear.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Entite JPA pour SchoolYear.
 */
@Entity
@Table(name = "school_year")
public class SchoolYearEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "etablissement_id", columnDefinition = "UUID", nullable = false)
    private UUID etablissementId;

    @Column(name = "libelle", nullable = false)
    private String libelle;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    @Column(name = "cloturee", nullable = false)
    private boolean cloturee;

    public SchoolYearEntity() {
    }

    public SchoolYearEntity(UUID id, UUID etablissementId, String libelle,
                            LocalDate dateDebut, LocalDate dateFin, boolean actif, boolean cloturee) {
        this.id = id;
        this.etablissementId = etablissementId;
        this.libelle = libelle;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.actif = actif;
        this.cloturee = cloturee;
    }

    public boolean isCloturee() { return cloturee; }
    public void setCloturee(boolean cloturee) { this.cloturee = cloturee; }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getEtablissementId() { return etablissementId; }
    public void setEtablissementId(UUID etablissementId) { this.etablissementId = etablissementId; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public SchoolYear toDomaine() {
        return new SchoolYear(
                new ml.kalanblowso.schoolyear.domain.vo.SchoolYearId(id),
                etablissementId, libelle, dateDebut, dateFin, actif, cloturee, List.of()
        );
    }
}
