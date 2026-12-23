package ml.kalanblowso.communication.domain.model;

import ml.kalanblowso.communication.domain.vo.NotificationId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NotificationTest {

    @Test
    void shouldRequireRecipientAndChannelAndContent() {
        assertThatThrownBy(() -> new Notification(
                new NotificationId(UUID.randomUUID()),
                null,
                "email",
                "Bonjour {{prenom}}"
        ))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("destinataire");

        assertThatThrownBy(() -> new Notification(
                new NotificationId(UUID.randomUUID()),
                UUID.randomUUID().toString(),
                null,
                "Bonjour {{prenom}}"
        ))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("canal");

        assertThatThrownBy(() -> new Notification(
                new NotificationId(UUID.randomUUID()),
                UUID.randomUUID().toString(),
                "email",
                null
        ))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("contenu");
    }
}
