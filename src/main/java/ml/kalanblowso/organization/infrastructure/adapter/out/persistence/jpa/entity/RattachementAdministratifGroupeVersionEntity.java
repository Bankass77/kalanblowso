package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

/**
 * Entite JPA pour la version bitemporelle d'un rattachement administratif-groupe.
 */
@Setter
@Getter
@Entity
@Table(name = "rattachement_administratif_groupe_version")
public class RattachementAdministratifGroupeVersionEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "aggregate_id", columnDefinition = "UUID", nullable = false)
    private UUID aggregateId;

    @Column(name = "groupe_scolaire_id", columnDefinition = "UUID", nullable = false)
    private UUID groupeScolaireId;

    @Column(name = "structure_administrative_id", columnDefinition = "UUID", nullable = false)
    private UUID structureAdministrativeId;

    @Column(name = "validite_debut", nullable = false)
    private LocalDate validiteDebut;

    @Column(name = "validite_fin")
    private LocalDate validiteFin;

    @Column(name = "connaissance_debut", nullable = false)
    private Instant connaissanceDebut;

    @Column(name = "connaissance_fin")
    private Instant connaissanceFin;

    @Column(name = "actor_id", columnDefinition = "UUID", nullable = false)
    private UUID actorId;

    @Column(name = "reason", nullable = false)
    private String reason;

    @Column(name = "operation", nullable = false)
    private String operation;

    public RattachementAdministratifGroupeVersionEntity() {
        // Constructeur par defaut requis par JPA
    }

}
