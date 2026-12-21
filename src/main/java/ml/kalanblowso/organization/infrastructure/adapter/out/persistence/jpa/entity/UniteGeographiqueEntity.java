package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.organization.domain.model.StatutUniteGeographique;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour l'aggregat UniteGeographique.
 */
@Entity
@Table(name = "unite_geographique")
public class UniteGeographiqueEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "type_unite_geographique_id", columnDefinition = "UUID", nullable = false)
    private UUID typeUniteGeographiqueId;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutUniteGeographique statut;

    public UniteGeographiqueEntity() {
        // Constructeur par defaut requis par JPA
    }

    public UniteGeographiqueEntity(UUID id, String code, String nom,
                                   UUID typeUniteGeographiqueId, StatutUniteGeographique statut) {
        this.id = id;
        this.code = code;
        this.nom = nom;
        this.typeUniteGeographiqueId = typeUniteGeographiqueId;
        this.statut = statut;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public UUID getTypeUniteGeographiqueId() { return typeUniteGeographiqueId; }
    public void setTypeUniteGeographiqueId(UUID typeUniteGeographiqueId) { this.typeUniteGeographiqueId = typeUniteGeographiqueId; }
    public StatutUniteGeographique getStatut() { return statut; }
    public void setStatut(StatutUniteGeographique statut) { this.statut = statut; }
}
