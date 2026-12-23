package ml.kalanblowso.communication.api;

import java.util.List;
import java.util.Optional;

public interface CommunicationFacade {
    Optional<List<NotificationView>> findNotifications(String recipientId);
}
