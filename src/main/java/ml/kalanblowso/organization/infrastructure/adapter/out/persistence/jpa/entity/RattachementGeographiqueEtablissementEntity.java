package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite JPA pour le rattachement geographique etablissement <-> commune.
 */
@Setter
@Getter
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

}
