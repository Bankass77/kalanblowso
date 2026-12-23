package ml.kalanblowso.communication.application.port.output;

/**
 * Port d'abstraction pour l'envoi de notifications (email/SMS).
 */
public interface NotificationProviderPort {
    void send(String recipientId, String channel, String content);
}
