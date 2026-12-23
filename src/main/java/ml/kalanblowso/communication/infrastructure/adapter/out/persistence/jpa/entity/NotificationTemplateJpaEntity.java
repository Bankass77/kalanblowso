package ml.kalanblowso.communication.infrastructure.adapter.out.persistence.jpa.entity;

import lombok.Getter;
import lombok.Setter;
import ml.kalanblowso.communication.domain.model.NotificationTemplate;
import jakarta.persistence.*;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "notification_template")
public class NotificationTemplateJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "channel", nullable = false)
    private String channel;

    @Column(name = "template", nullable = false)
    private String template;

    public NotificationTemplateJpaEntity() {}

    public NotificationTemplateJpaEntity(UUID id, String name, String channel, String template) {
        this.id = id;
        this.name = name;
        this.channel = channel;
        this.template = template;
    }

    public NotificationTemplate toDomaine() {
        return new NotificationTemplate(id, name, channel, template);
    }
}
