package ml.kalanblowso.finance.infrastructure.adapter.out.persistence.jpa.entity;

import ml.kalanblowso.finance.domain.model.Invoice;
import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite JPA pour Invoice.
 */
@Entity
@Table(name = "invoice")
public class InvoiceEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "learner_id", columnDefinition = "UUID", nullable = false)
    private UUID learnerId;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "statut", nullable = false)
    @Enumerated(EnumType.STRING)
    private InvoiceStatus statut;

    @Column(name = "date_emission", nullable = false)
    private LocalDate dateEmission;

    public InvoiceEntity() {
    }

    public InvoiceEntity(UUID id, UUID learnerId, BigDecimal amount,
                         InvoiceStatus statut, LocalDate dateEmission) {
        this.id = id;
        this.learnerId = learnerId;
        this.amount = amount;
        this.statut = statut;
        this.dateEmission = dateEmission;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getLearnerId() { return learnerId; }
    public void setLearnerId(UUID learnerId) { this.learnerId = learnerId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public InvoiceStatus getStatut() { return statut; }
    public void setStatut(InvoiceStatus statut) { this.statut = statut; }
    public LocalDate getDateEmission() { return dateEmission; }
    public void setDateEmission(LocalDate dateEmission) { this.dateEmission = dateEmission; }

    public Invoice toDomaine() {
        return new Invoice(
                new ml.kalanblowso.finance.domain.vo.InvoiceId(id),
                learnerId, amount, statut, dateEmission
        );
    }
}
