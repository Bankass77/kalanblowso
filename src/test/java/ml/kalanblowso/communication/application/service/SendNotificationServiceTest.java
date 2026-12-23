package ml.kalanblowso.communication.application.service;

import ml.kalanblowso.communication.application.command.SendNotificationCmd;
import ml.kalanblowso.communication.application.port.in.SendNotificationUseCase;
import ml.kalanblowso.communication.application.port.output.NotificationProviderPort;
import ml.kalanblowso.communication.application.port.output.NotificationRepository;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SendNotificationServiceTest {

    @Test
    void shouldNotBlockBusinessTransactionOnProviderFailure() {
        NotificationRepository repository = mock(NotificationRepository.class);
        NotificationProviderPort provider = mock(NotificationProviderPort.class);

        doThrow(new RuntimeException("SMTP down"))
                .when(provider).send(any(), any(), any());

        SendNotificationUseCase service = new SendNotificationService(repository, provider);

        SendNotificationCmd cmd = new SendNotificationCmd(
                UUID.randomUUID(),
                "user-1",
                "email",
                "Bonjour {{prenom}}"
        );

        // Should not throw even if provider fails
        service.send(cmd);

        verify(repository).save(any());
    }
}
