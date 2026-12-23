package ml.kalanblowso.communication.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.communication.domain.model.NotificationDelivery;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "notification_delivery")
public class NotificationDeliveryJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "notification_id", columnDefinition = "UUID", nullable = false)
    private UUID notificationId;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "error_message")
    private String errorMessage;

    public NotificationDeliveryJpaEntity() {}

    public NotificationDeliveryJpaEntity(UUID id, UUID notificationId, String status, String errorMessage) {
        this.id = id;
        this.notificationId = notificationId;
        this.status = status;
        this.errorMessage = errorMessage;
    }

    public NotificationDelivery toDomaine() {
        return new NotificationDelivery(id, notificationId, status, errorMessage);
    }
}
