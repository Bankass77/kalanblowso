package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.organization.domain.model.StatutReference;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour le referentiel TypeStructureAdministrative.
 */
@Entity
@Table(name = "type_structure_administrative")
public class TypeStructureAdministrativeEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "libelle", nullable = false)
    private String libelle;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutReference statut;

    public TypeStructureAdministrativeEntity() {
        // Constructeur par defaut requis par JPA
    }

    public TypeStructureAdministrativeEntity(UUID id, String code, String libelle, String description, StatutReference statut) {
        this.id = id;
        this.code = code;
        this.libelle = libelle;
        this.description = description;
        this.statut = statut;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public StatutReference getStatut() { return statut; }
    public void setStatut(StatutReference statut) { this.statut = statut; }
}
