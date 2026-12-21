package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

/**
 * Entite JPA pour la version bitemporelle de StructureAdministrative.
 */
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

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getAggregateId() { return aggregateId; }
    public void setAggregateId(UUID aggregateId) { this.aggregateId = aggregateId; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public UUID getTypeStructureAdministrativeId() { return typeStructureAdministrativeId; }
    public void setTypeStructureAdministrativeId(UUID typeStructureAdministrativeId) { this.typeStructureAdministrativeId = typeStructureAdministrativeId; }
    public StatutStructureAdministrative getStatut() { return statut; }
    public void setStatut(StatutStructureAdministrative statut) { this.statut = statut; }
    public LocalDate getValiditeDebut() { return validiteDebut; }
    public void setValiditeDebut(LocalDate validiteDebut) { this.validiteDebut = validiteDebut; }
    public LocalDate getValiditeFin() { return validiteFin; }
    public void setValiditeFin(LocalDate validiteFin) { this.validiteFin = validiteFin; }
    public Instant getConnaissanceDebut() { return connaissanceDebut; }
    public void setConnaissanceDebut(Instant connaissanceDebut) { this.connaissanceDebut = connaissanceDebut; }
    public Instant getConnaissanceFin() { return connaissanceFin; }
    public void setConnaissanceFin(Instant connaissanceFin) { this.connaissanceFin = connaissanceFin; }
    public UUID getActorId() { return actorId; }
    public void setActorId(UUID actorId) { this.actorId = actorId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }
}
