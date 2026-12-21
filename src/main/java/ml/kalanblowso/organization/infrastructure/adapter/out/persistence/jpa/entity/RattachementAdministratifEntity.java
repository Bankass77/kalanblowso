package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite JPA pour le rattachement administratif etablissement <-> structure administrative.
 */
@Entity
@Table(name = "rattachement_administratif")
public class RattachementAdministratifEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "etablissement_id", columnDefinition = "UUID", nullable = false)
    private UUID etablissementId;

    @Column(name = "structure_administrative_id", columnDefinition = "UUID", nullable = false)
    private UUID structureAdministrativeId;

    @Column(name = "validite_debut", nullable = false)
    private LocalDate validiteDebut;

    @Column(name = "validite_fin")
    private LocalDate validiteFin;

    public RattachementAdministratifEntity() {
        // Constructeur par defaut requis par JPA
    }

    public RattachementAdministratifEntity(UUID id, UUID etablissementId, UUID structureAdministrativeId,
                                           LocalDate validiteDebut, LocalDate validiteFin) {
        this.id = id;
        this.etablissementId = etablissementId;
        this.structureAdministrativeId = structureAdministrativeId;
        this.validiteDebut = validiteDebut;
        this.validiteFin = validiteFin;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getEtablissementId() { return etablissementId; }
    public void setEtablissementId(UUID etablissementId) { this.etablissementId = etablissementId; }
    public UUID getStructureAdministrativeId() { return structureAdministrativeId; }
    public void setStructureAdministrativeId(UUID structureAdministrativeId) { this.structureAdministrativeId = structureAdministrativeId; }
    public LocalDate getValiditeDebut() { return validiteDebut; }
    public void setValiditeDebut(LocalDate validiteDebut) { this.validiteDebut = validiteDebut; }
    public LocalDate getValiditeFin() { return validiteFin; }
    public void setValiditeFin(LocalDate validiteFin) { this.validiteFin = validiteFin; }
}
