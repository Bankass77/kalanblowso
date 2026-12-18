package ml.kalanblowso.organization.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.organization.domain.model.StatutEtablissement;
import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entite JPA pour l'aggregat Etablissement.
 */
@Entity
@Table(name = "etablissement")
public class EtablissementEntity {

    @Id
    @GeneratedValue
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

    // Constructeur par defaut requis par JPA
    public EtablissementEntity() {
    }

    public EtablissementEntity(UUID id, String code, String nomOfficiel, String nomUsuel,
                               String adresse, Double latitude, Double longitude,
                               UUID typeEtablissementId, UUID statutJuridiqueId, StatutEtablissement statut) {
        this.id = id;
        this.code = code;
        this.nomOfficiel = nomOfficiel;
        this.nomUsuel = nomUsuel;
        this.adresse = adresse;
        this.latitude = latitude;
        this.longitude = longitude;
        this.typeEtablissementId = typeEtablissementId;
        this.statutJuridiqueId = statutJuridiqueId;
        this.statut = statut;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNomOfficiel() { return nomOfficiel; }
    public void setNomOfficiel(String nomOfficiel) { this.nomOfficiel = nomOfficiel; }
    public String getNomUsuel() { return nomUsuel; }
    public void setNomUsuel(String nomUsuel) { this.nomUsuel = nomUsuel; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public UUID getTypeEtablissementId() { return typeEtablissementId; }
    public void setTypeEtablissementId(UUID typeEtablissementId) { this.typeEtablissementId = typeEtablissementId; }
    public UUID getStatutJuridiqueId() { return statutJuridiqueId; }
    public void setStatutJuridiqueId(UUID statutJuridiqueId) { this.statutJuridiqueId = statutJuridiqueId; }
    public StatutEtablissement getStatut() { return statut; }
    public void setStatut(StatutEtablissement statut) { this.statut = statut; }
}
