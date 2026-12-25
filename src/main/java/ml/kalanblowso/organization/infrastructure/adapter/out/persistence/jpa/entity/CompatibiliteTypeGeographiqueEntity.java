package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.organization.domain.model.StatutReference;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour la regle de compatibilite entre types geographiques.
 */
@Setter
@Getter
@Entity
@Table(name = "compatibilite_type_geographique")
public class CompatibiliteTypeGeographiqueEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "type_parent_id", columnDefinition = "UUID", nullable = false)
    private UUID typeParentId;

    @Column(name = "type_enfant_id", columnDefinition = "UUID", nullable = false)
    private UUID typeEnfantId;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutReference statut;

    public CompatibiliteTypeGeographiqueEntity() {
        // Constructeur par defaut requis par JPA
    }

    public CompatibiliteTypeGeographiqueEntity(UUID id, UUID typeParentId, UUID typeEnfantId, StatutReference statut) {
        this.id = id;
        this.typeParentId = typeParentId;
        this.typeEnfantId = typeEnfantId;
        this.statut = statut;
    }

}
