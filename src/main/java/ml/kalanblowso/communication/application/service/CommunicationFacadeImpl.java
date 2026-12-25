package ml.kalanblowso.communication.application.service;

import ml.kalanblowso.communication.api.CommunicationFacade;
import ml.kalanblowso.communication.api.NotificationView;
import ml.kalanblowso.communication.application.port.output.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CommunicationFacadeImpl implements CommunicationFacade {

    private final NotificationRepository notificationRepository;

    public CommunicationFacadeImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public Optional<List<NotificationView>> findNotifications(String recipientId) {
        // Le domaine Notification ne porte pas de statut de livraison : status reste null.
        List<NotificationView> views = notificationRepository.findByRecipientId(recipientId).stream()
                .map(notification -> new NotificationView(
                        notification.id(),
                        notification.recipientId(),
                        notification.channel(),
                        notification.content(),
                        null))
                .toList();
        return Optional.of(views);
    }
}
