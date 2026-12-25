package ml.kalanblowso.communication.domain.model;

import ml.kalanblowso.communication.domain.vo.NotificationId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NotificationTest {

    @Test
    void shouldRequireRecipientAndChannelAndContent() {
        NotificationId notificationId = new NotificationId(UUID.randomUUID());
        assertThatThrownBy(() -> new Notification(
                notificationId,
                null,
                "email",
                "Bonjour {{prenom}}"
        ))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("destinataire");

        String string = UUID.randomUUID().toString();
        assertThatThrownBy(() -> new Notification(
                notificationId,
                string,
                null,
                "Bonjour {{prenom}}"
        ))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("canal");


        assertThatThrownBy(() -> {

            new Notification(
                    notificationId,
                    string,
                    "email",
                    null
            );
        })
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("contenu");
    }
}
