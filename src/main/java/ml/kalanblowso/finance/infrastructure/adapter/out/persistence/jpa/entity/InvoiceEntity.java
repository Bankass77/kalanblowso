package ml.kalanblowso.finance.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.finance.domain.model.Invoice;
import ml.kalanblowso.finance.domain.model.InvoiceStatus;
import ml.kalanblowso.finance.domain.vo.InvoiceId;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Entite JPA pour Invoice.
 */
@Setter
@Getter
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

    public Invoice toDomaine() {
        return new Invoice(
                new InvoiceId(id),
                learnerId, amount, statut, dateEmission
        );
    }
}
