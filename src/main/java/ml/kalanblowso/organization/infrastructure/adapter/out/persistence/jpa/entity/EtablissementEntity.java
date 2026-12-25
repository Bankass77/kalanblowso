package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour l'aggregat Etablissement.
 */
@Setter
@Getter
@Entity
@Table(name = "etablissement")
public class EtablissementEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "code", nullable = false, unique = true)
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

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutEtablissement statut;

    public EtablissementEntity() {
        // Constructeur par defaut requis par JPA
    }

}
