package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.organization.domain.model.StatutReference;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

/**
 * Entite JPA pour la version bitemporelle d'une compatibilite type geographique.
 */
@Setter
@Getter
@Entity
@Table(name = "compatibilite_type_geographique_version")
public class CompatibiliteTypeGeographiqueVersionEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "aggregate_id", columnDefinition = "UUID", nullable = false)
    private UUID aggregateId;

    @Column(name = "type_parent_id", columnDefinition = "UUID", nullable = false)
    private UUID typeParentId;

    @Column(name = "type_enfant_id", columnDefinition = "UUID", nullable = false)
    private UUID typeEnfantId;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutReference statut;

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

    public CompatibiliteTypeGeographiqueVersionEntity() {
        // Constructeur par defaut requis par JPA
    }

}
