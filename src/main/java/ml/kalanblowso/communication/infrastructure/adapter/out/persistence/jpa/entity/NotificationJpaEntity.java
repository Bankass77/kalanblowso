package ml.kalanblowso.communication.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.communication.domain.model.Notification;
import ml.kalanblowso.communication.domain.vo.NotificationId;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "notification")
public class NotificationJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "recipient_id", nullable = false)
    private String recipientId;

    @Column(name = "channel", nullable = false)
    private String channel;

    @Column(name = "content", nullable = false)
    private String content;

    public NotificationJpaEntity() {}

    public NotificationJpaEntity(UUID id, String recipientId, String channel, String content) {
        this.id = id;
        this.recipientId = recipientId;
        this.channel = channel;
        this.content = content;
    }

    public Notification toDomaine() {
        return new Notification(
                new NotificationId(id),
                recipientId, channel, content
        );
    }
}
