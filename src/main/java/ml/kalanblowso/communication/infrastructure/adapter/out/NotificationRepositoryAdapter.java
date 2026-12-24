package ml.kalanblowso.communication.infrastructure.adapter.out;

import ml.kalanblowso.communication.application.port.output.NotificationRepository;
import ml.kalanblowso.communication.domain.model.Notification;
import ml.kalanblowso.communication.domain.vo.NotificationId;
import ml.kalanblowso.communication.infrastructure.adapter.out.persistence.jpa.entity.NotificationJpaEntity;
import ml.kalanblowso.communication.infrastructure.adapter.out.persistence.jpa.repository.NotificationJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class NotificationRepositoryAdapter implements NotificationRepository {

    private final NotificationJpaRepository notificationJpaRepository;

    public NotificationRepositoryAdapter(NotificationJpaRepository notificationJpaRepository) {
        this.notificationJpaRepository = notificationJpaRepository;
    }

    @Override
    public Optional<Notification> findById(NotificationId id) {
        return notificationJpaRepository.findById(id.getId()).map(NotificationJpaEntity::toDomaine);
    }

    @Override
    public boolean existsById(NotificationId id) {
        return notificationJpaRepository.existsById(id.getId());
    }

    @Override
    public java.util.List<Notification> findByRecipientId(String recipientId) {
        return notificationJpaRepository.findByRecipientId(recipientId).stream()
                .map(NotificationJpaEntity::toDomaine)
                .toList();
    }

    @Override
    public void save(Notification notification) {
        notificationJpaRepository.save(new NotificationJpaEntity(
                notification.id().getId(),
                notification.recipientId(),
                notification.channel(),
                notification.content()
        ));
    }
}
