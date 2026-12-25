package ml.kalanblowso.reporting.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "report_read_model",
        uniqueConstraints = @UniqueConstraint(name = "uk_report_read_model_kind_scope_indicator",
                columnNames = {"kind", "scope_id", "indicator_key"}))
public class ReportReadModelJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "dashboard_id", columnDefinition = "UUID", nullable = false)
    private UUID dashboardId;

    @Column(name = "kind", nullable = false)
    private String kind;

    @Column(name = "scope_id", nullable = false)
    private String scopeId;

    @Column(name = "indicator_key", nullable = false)
    private String indicatorKey;

    @Column(name = "indicator_value")
    private Double indicatorValue;

    public ReportReadModelJpaEntity() {}

    public ReportReadModelJpaEntity(UUID id, UUID dashboardId, String kind, String scopeId, String indicatorKey, Double indicatorValue) {
        this.id = id;
        this.dashboardId = dashboardId;
        this.kind = kind;
        this.scopeId = scopeId;
        this.indicatorKey = indicatorKey;
        this.indicatorValue = indicatorValue;
    }
}
