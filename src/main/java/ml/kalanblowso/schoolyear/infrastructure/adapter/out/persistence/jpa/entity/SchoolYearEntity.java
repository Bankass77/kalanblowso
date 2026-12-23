package ml.kalanblowso.schoolyear.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.schoolyear.domain.model.SchoolYear;
import ml.kalanblowso.schoolyear.domain.vo.SchoolYearId;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Entite JPA pour SchoolYear.
 */
@Setter
@Getter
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

    public SchoolYear toDomaine() {
        return new SchoolYear(
                new SchoolYearId(id),
                etablissementId, libelle, dateDebut, dateFin, actif, cloturee, List.of()
        );
    }
}
