package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite JPA pour la relation hierarchique entre unites geographiques.
 */
@Entity
@Table(name = "relation_hierarchique_geographique")
public class RelationHierarchiqueGeographiqueEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "unite_parent_id", columnDefinition = "UUID", nullable = false)
    private UUID uniteParentId;

    @Column(name = "unite_enfant_id", columnDefinition = "UUID", nullable = false)
    private UUID uniteEnfantId;

    @Column(name = "validite_debut", nullable = false)
    private LocalDate validiteDebut;

    @Column(name = "validite_fin")
    private LocalDate validiteFin;

    public RelationHierarchiqueGeographiqueEntity() {
        // Constructeur par defaut requis par JPA
    }

    public RelationHierarchiqueGeographiqueEntity(UUID id, UUID uniteParentId, UUID uniteEnfantId,
                                                  LocalDate validiteDebut, LocalDate validiteFin) {
        this.id = id;
        this.uniteParentId = uniteParentId;
        this.uniteEnfantId = uniteEnfantId;
        this.validiteDebut = validiteDebut;
        this.validiteFin = validiteFin;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getUniteParentId() { return uniteParentId; }
    public void setUniteParentId(UUID uniteParentId) { this.uniteParentId = uniteParentId; }
    public UUID getUniteEnfantId() { return uniteEnfantId; }
    public void setUniteEnfantId(UUID uniteEnfantId) { this.uniteEnfantId = uniteEnfantId; }
    public LocalDate getValiditeDebut() { return validiteDebut; }
    public void setValiditeDebut(LocalDate validiteDebut) { this.validiteDebut = validiteDebut; }
    public LocalDate getValiditeFin() { return validiteFin; }
    public void setValiditeFin(LocalDate validiteFin) { this.validiteFin = validiteFin; }
}
