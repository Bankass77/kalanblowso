package ml.kalanblowso.communication.application.service;

import ml.kalanblowso.communication.api.NotificationView;
import ml.kalanblowso.communication.application.port.output.NotificationRepository;
import ml.kalanblowso.communication.domain.model.Notification;
import ml.kalanblowso.communication.domain.vo.NotificationId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CommunicationFacadeImplTest {

    @Test
    void shouldFindNotificationsByRecipient() {
        NotificationRepository repository = mock(NotificationRepository.class);
        CommunicationFacadeImpl facade = new CommunicationFacadeImpl(repository);
        NotificationId id = new NotificationId(UUID.randomUUID());
        when(repository.findByRecipientId("parent-1")).thenReturn(List.of(
                new Notification(id, "parent-1", "email", "Bienvenue")));

        Optional<List<NotificationView>> views = facade.findNotifications("parent-1");

        assertThat(views).isPresent();
        assertThat(views.get()).hasSize(1);
        assertThat(views.get().get(0).id()).isEqualTo(id);
        assertThat(views.get().get(0).recipientId()).isEqualTo("parent-1");
        assertThat(views.get().get(0).channel()).isEqualTo("email");
        assertThat(views.get().get(0).content()).isEqualTo("Bienvenue");
    }
}
