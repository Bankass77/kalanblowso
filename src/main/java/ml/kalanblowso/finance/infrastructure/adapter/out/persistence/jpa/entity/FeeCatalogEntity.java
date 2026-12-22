package ml.kalanblowso.finance.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.finance.domain.model.FeeCatalog;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Entite JPA pour FeeCatalog.
 */
@Entity
@Table(name = "fee_catalog")
public class FeeCatalogEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "etablissement_id", columnDefinition = "UUID", nullable = false)
    private UUID etablissementId;

    @Column(name = "libelle", nullable = false)
    private String libelle;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "actif", nullable = false)
    private boolean actif;

    public FeeCatalogEntity() {
    }

    public FeeCatalogEntity(UUID id, UUID etablissementId, String libelle,
                            BigDecimal amount, boolean actif) {
        this.id = id;
        this.etablissementId = etablissementId;
        this.libelle = libelle;
        this.amount = amount;
        this.actif = actif;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getEtablissementId() { return etablissementId; }
    public void setEtablissementId(UUID etablissementId) { this.etablissementId = etablissementId; }
    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public FeeCatalog toDomaine() {
        return new FeeCatalog(id, etablissementId, libelle, amount, actif);
    }
}
