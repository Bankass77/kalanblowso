package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.organization.domain.model.StatutStructureAdministrative;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour l'aggregat StructureAdministrative.
 */
@Setter
@Getter
@Entity
@Table(name = "structure_administrative")
public class StructureAdministrativeEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "code", nullable = false, unique = true)
    private String code;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "type_structure_administrative_id", columnDefinition = "UUID", nullable = false)
    private UUID typeStructureAdministrativeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutStructureAdministrative statut;

    public StructureAdministrativeEntity() {
        // Constructeur par defaut requis par JPA
    }

    public StructureAdministrativeEntity(UUID id, String code, String nom,
                                         UUID typeStructureAdministrativeId, StatutStructureAdministrative statut) {
        this.id = id;
        this.code = code;
        this.nom = nom;
        this.typeStructureAdministrativeId = typeStructureAdministrativeId;
        this.statut = statut;
    }

}
