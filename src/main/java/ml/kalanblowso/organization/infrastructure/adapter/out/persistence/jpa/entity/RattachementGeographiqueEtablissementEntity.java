package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite JPA pour le rattachement geographique etablissement <-> commune.
 */
@Entity
@Table(name = "rattachement_geographique_etablissement")
public class RattachementGeographiqueEtablissementEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "etablissement_id", columnDefinition = "UUID", nullable = false)
    private UUID etablissementId;

    @Column(name = "commune_id", columnDefinition = "UUID", nullable = false)
    private UUID communeId;

    @Column(name = "validite_debut", nullable = false)
    private LocalDate validiteDebut;

    @Column(name = "validite_fin")
    private LocalDate validiteFin;

    public RattachementGeographiqueEtablissementEntity() {
        // Constructeur par defaut requis par JPA
    }

    public RattachementGeographiqueEtablissementEntity(UUID id, UUID etablissementId, UUID communeId,
                                                       LocalDate validiteDebut, LocalDate validiteFin) {
        this.id = id;
        this.etablissementId = etablissementId;
        this.communeId = communeId;
        this.validiteDebut = validiteDebut;
        this.validiteFin = validiteFin;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getEtablissementId() { return etablissementId; }
    public void setEtablissementId(UUID etablissementId) { this.etablissementId = etablissementId; }
    public UUID getCommuneId() { return communeId; }
    public void setCommuneId(UUID communeId) { this.communeId = communeId; }
    public LocalDate getValiditeDebut() { return validiteDebut; }
    public void setValiditeDebut(LocalDate validiteDebut) { this.validiteDebut = validiteDebut; }
    public LocalDate getValiditeFin() { return validiteFin; }
    public void setValiditeFin(LocalDate validiteFin) { this.validiteFin = validiteFin; }
}
