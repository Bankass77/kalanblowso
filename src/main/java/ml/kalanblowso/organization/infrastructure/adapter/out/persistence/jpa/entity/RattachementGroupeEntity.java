package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite JPA pour le rattachement etablissement <-> groupe scolaire.
 */
@Setter
@Getter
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

}
