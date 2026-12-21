package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite JPA pour le rattachement etablissement <-> groupe scolaire.
 */
@Entity
@Table(name = "rattachement_groupe")
public class RattachementGroupeEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "etablissement_id", columnDefinition = "UUID", nullable = false)
    private UUID etablissementId;

    @Column(name = "groupe_scolaire_id", columnDefinition = "UUID", nullable = false)
    private UUID groupeScolaireId;

    @Column(name = "validite_debut", nullable = false)
    private LocalDate validiteDebut;

    @Column(name = "validite_fin")
    private LocalDate validiteFin;

    public RattachementGroupeEntity() {
        // Constructeur par defaut requis par JPA
    }

    public RattachementGroupeEntity(UUID id, UUID etablissementId, UUID groupeScolaireId,
                                    LocalDate validiteDebut, LocalDate validiteFin) {
        this.id = id;
        this.etablissementId = etablissementId;
        this.groupeScolaireId = groupeScolaireId;
        this.validiteDebut = validiteDebut;
        this.validiteFin = validiteFin;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getEtablissementId() { return etablissementId; }
    public void setEtablissementId(UUID etablissementId) { this.etablissementId = etablissementId; }
    public UUID getGroupeScolaireId() { return groupeScolaireId; }
    public void setGroupeScolaireId(UUID groupeScolaireId) { this.groupeScolaireId = groupeScolaireId; }
    public LocalDate getValiditeDebut() { return validiteDebut; }
    public void setValiditeDebut(LocalDate validiteDebut) { this.validiteDebut = validiteDebut; }
    public LocalDate getValiditeFin() { return validiteFin; }
    public void setValiditeFin(LocalDate validiteFin) { this.validiteFin = validiteFin; }
}
