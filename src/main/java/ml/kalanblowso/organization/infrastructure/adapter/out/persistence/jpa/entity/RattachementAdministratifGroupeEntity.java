package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite JPA pour le rattachement administratif groupe scolaire <-> structure administrative.
 */
@Entity
@Table(name = "rattachement_administratif_groupe")
public class RattachementAdministratifGroupeEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "groupe_scolaire_id", columnDefinition = "UUID", nullable = false)
    private UUID groupeScolaireId;

    @Column(name = "structure_administrative_id", columnDefinition = "UUID", nullable = false)
    private UUID structureAdministrativeId;

    @Column(name = "validite_debut", nullable = false)
    private LocalDate validiteDebut;

    @Column(name = "validite_fin")
    private LocalDate validiteFin;

    public RattachementAdministratifGroupeEntity() {
        // Constructeur par defaut requis par JPA
    }

    public RattachementAdministratifGroupeEntity(UUID id, UUID groupeScolaireId, UUID structureAdministrativeId,
                                                 LocalDate validiteDebut, LocalDate validiteFin) {
        this.id = id;
        this.groupeScolaireId = groupeScolaireId;
        this.structureAdministrativeId = structureAdministrativeId;
        this.validiteDebut = validiteDebut;
        this.validiteFin = validiteFin;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getGroupeScolaireId() { return groupeScolaireId; }
    public void setGroupeScolaireId(UUID groupeScolaireId) { this.groupeScolaireId = groupeScolaireId; }
    public UUID getStructureAdministrativeId() { return structureAdministrativeId; }
    public void setStructureAdministrativeId(UUID structureAdministrativeId) { this.structureAdministrativeId = structureAdministrativeId; }
    public LocalDate getValiditeDebut() { return validiteDebut; }
    public void setValiditeDebut(LocalDate validiteDebut) { this.validiteDebut = validiteDebut; }
    public LocalDate getValiditeFin() { return validiteFin; }
    public void setValiditeFin(LocalDate validiteFin) { this.validiteFin = validiteFin; }
}
