package ml.kalanblowso.communication.application.port.output;

import ml.kalanblowso.communication.domain.model.Notification;
import ml.kalanblowso.communication.domain.vo.NotificationId;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository {
    Optional<Notification> findById(NotificationId id);
    boolean existsById(NotificationId id);
    void save(Notification notification);
    List<Notification> findByRecipientId(String recipientId);
}
