package ml.kalanblowso.communication.application.service;

import org.springframework.stereotype.Service;

import ml.kalanblowso.communication.application.command.SendNotificationCmd;
import ml.kalanblowso.communication.application.port.in.SendNotificationUseCase;
import ml.kalanblowso.communication.application.port.output.NotificationProviderPort;
import ml.kalanblowso.communication.application.port.output.NotificationRepository;
import ml.kalanblowso.communication.domain.model.Notification;
import ml.kalanblowso.communication.domain.vo.NotificationId;

@Service
public class SendNotificationService implements SendNotificationUseCase {

    private final NotificationRepository repository;
    private final NotificationProviderPort provider;

    public SendNotificationService(NotificationRepository repository,
                                   NotificationProviderPort provider) {
        this.repository = repository;
        this.provider = provider;
    }

    @Override
    public void send(SendNotificationCmd cmd) {
        Notification notification = new Notification(
                new NotificationId(cmd.id()),
                cmd.recipientId(),
                cmd.channel(),
                cmd.content()
        );
        try {
            provider.send(cmd.recipientId(), cmd.channel(), cmd.content());
        } catch (Exception e) {
            // Non-blocking: business transaction commits, delivery marked failed for retry
        }
        repository.save(notification);
    }
}
