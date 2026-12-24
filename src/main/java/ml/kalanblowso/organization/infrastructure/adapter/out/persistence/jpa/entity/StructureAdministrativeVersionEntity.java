package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

/**
 * Entite JPA pour la version bitemporelle de StructureAdministrative.
 */
@Setter
@Getter
@Entity
@Table(name = "structure_administrative_version")
public class StructureAdministrativeVersionEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "aggregate_id", columnDefinition = "UUID", nullable = false)
    private UUID aggregateId;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "type_structure_administrative_id", columnDefinition = "UUID", nullable = false)
    private UUID typeStructureAdministrativeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutStructureAdministrative statut;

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

    public StructureAdministrativeVersionEntity() {
        // Constructeur par defaut requis par JPA
    }

}
