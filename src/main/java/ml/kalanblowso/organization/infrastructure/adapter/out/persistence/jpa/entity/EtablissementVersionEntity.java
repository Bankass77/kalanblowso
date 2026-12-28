package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

/**
 * Entite JPA pour la version bitemporelle d'Etablissement.
 */
@Setter
@Getter
@Entity
@Table(name = "etablissement_version")
public class EtablissementVersionEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "aggregate_id", columnDefinition = "UUID", nullable = false)
    private UUID aggregateId;

    @Column(name = "code", nullable = false)
    private String code;

    @Column(name = "nom_officiel", nullable = false)
    private String nomOfficiel;

    @Column(name = "nom_usuel")
    private String nomUsuel;

    @Column(name = "adresse")
    private String adresse;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

    @Column(name = "type_etablissement_id", columnDefinition = "UUID", nullable = false)
    private UUID typeEtablissementId;

    @Column(name = "statut_juridique_id", columnDefinition = "UUID", nullable = false)
    private UUID statutJuridiqueId;

    public void setStatutJuridiqueId(UUID statutJuridiqueId) { this.statutJuridiqueId = statutJuridiqueId; }
    public UUID getStatutJuridiqueId() { return statutJuridiqueId; }

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutEtablissement statut;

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

    public EtablissementVersionEntity() {
        // Constructeur par defaut requis par JPA
    }

}
