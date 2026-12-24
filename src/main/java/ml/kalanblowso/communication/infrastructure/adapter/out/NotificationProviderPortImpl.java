package ml.kalanblowso.communication.infrastructure.adapter.out;

import ml.kalanblowso.communication.application.port.output.NotificationProviderPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Adaptateur fournisseur de notifications pour l'etape 1 : aucun envoi reel
 * (email/SMS a brancher ulterieurement), journalisation uniquement.
 * Le contenu n'est jamais logge (donnees potentiellement personnelles).
 */
@Component
public class NotificationProviderPortImpl implements NotificationProviderPort {

    private static final Logger log = LoggerFactory.getLogger(NotificationProviderPortImpl.class);

    @Override
    public void send(String recipientId, String channel, String content) {
        log.info("Notification {} pour destinataire {} (envoi reel non branche en etape 1)", channel, recipientId);
    }
}
